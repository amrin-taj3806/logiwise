
package LOGIWISE.controller;

import LOGIWISE.entity.*;
import LOGIWISE.repository.*;

import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

@RestController
@RequestMapping("/api/v1/cost-anomalies")
@CrossOrigin(origins = "*")
public class CostAnomalyController {

    private final CostAnomalyRepository anomalyRepository;
    private final ShipmentRepository shipmentRepository;
    private final RouteRepository routeRepository;
    private final FuelRecordRepository fuelRepository;
    private final OperationalExpenseRepository operationalRepository;

    public CostAnomalyController(
            CostAnomalyRepository anomalyRepository,
            ShipmentRepository shipmentRepository,
            RouteRepository routeRepository,
            FuelRecordRepository fuelRepository,
            OperationalExpenseRepository operationalRepository) {

        this.anomalyRepository = anomalyRepository;
        this.shipmentRepository = shipmentRepository;
        this.routeRepository = routeRepository;
        this.fuelRepository = fuelRepository;
        this.operationalRepository = operationalRepository;
    }

    // GET ALL COST ANOMALIES
    @GetMapping
    public List<CostAnomaly> getAllAnomalies() {
        return anomalyRepository.findAll();
    }

    // SCAN COSTS AND DETECT ANOMALIES
    @PostMapping("/scan")
    public Map<String, Object> scanCosts() {

        // Clear previous scan results
        anomalyRepository.deleteAll();

        int detected = 0;

        // 1. SHIPMENT COST OVERRUN DETECTION
        for (Shipment shipment : shipmentRepository.findAll()) {

            // Shipment stores costs as Double.
            // Convert them to BigDecimal for calculations.
            BigDecimal estimated = shipment.getEstimatedCost() == null
                    ? null
                    : BigDecimal.valueOf(shipment.getEstimatedCost());

            BigDecimal actual = shipment.getActualCost() == null
                    ? null
                    : BigDecimal.valueOf(shipment.getActualCost());

            if (estimated != null && actual != null
                    && estimated.compareTo(BigDecimal.ZERO) > 0) {

                BigDecimal excess = actual.subtract(estimated);

                BigDecimal threshold = estimated.multiply(
                        new BigDecimal("0.10"));

                if (excess.compareTo(threshold) > 0) {

                    saveAnomaly(
                            "SHIPMENT_COST_OVERRUN",

                            excess.compareTo(
                                    estimated.multiply(
                                            new BigDecimal("0.25")))
                                    > 0 ? "HIGH" : "MEDIUM",

                            "Shipment cost exceeded estimate",

                            "Shipment " + shipment.getShipmentCode()
                                    + " has an actual cost of Rs. " + actual
                                    + " against an estimated cost of Rs. "
                                    + estimated + ".",

                            shipment.getShipmentCode(),
                            null,
                            estimated,
                            actual,
                            excess,

                            "Review shipment expenses and identify the source of the overrun."
                    );

                    detected++;
                }
            }
        }

        // 2. ROUTE COST OVERRUN DETECTION
        for (Route route : routeRepository.findAll()) {

            BigDecimal estimated = route.getEstimatedCost();
            BigDecimal actual = route.getActualCost();

            if (estimated != null && actual != null
                    && estimated.compareTo(BigDecimal.ZERO) > 0) {

                BigDecimal excess = actual.subtract(estimated);

                BigDecimal threshold = estimated.multiply(
                        new BigDecimal("0.10"));

                if (excess.compareTo(threshold) > 0) {

                    saveAnomaly(
                            "ROUTE_COST_OVERRUN",
                            "MEDIUM",
                            "Route operating cost is unusually high",

                            route.getRouteName()
                                    + " has an actual cost of Rs. " + actual
                                    + " compared with an estimate of Rs. "
                                    + estimated + ".",

                            null,
                            null,
                            estimated,
                            actual,
                            excess,

                            "Compare fuel, toll and other expenses for this route."
                    );

                    detected++;
                }
            }
        }

        // 3. FUEL PRICE ANOMALY DETECTION
        List<FuelRecord> fuelRecords = fuelRepository.findAll();

        Map<String, List<FuelRecord>> fuelGroups = new HashMap<>();

        for (FuelRecord fuel : fuelRecords) {

            String fuelType = fuel.getFuelType();

            if (fuelType == null || fuelType.isBlank()) {
                continue;
            }

            fuelGroups.computeIfAbsent(
                    fuelType.toLowerCase(),
                    key -> new ArrayList<>()
            ).add(fuel);
        }

        for (Map.Entry<String, List<FuelRecord>> entry
                : fuelGroups.entrySet()) {

            List<FuelRecord> group = entry.getValue();

            if (group.size() < 2) {
                continue;
            }

            BigDecimal totalPrice = group.stream()
                    .map(FuelRecord::getPricePerLitre)
                    .filter(Objects::nonNull)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            long validCount = group.stream()
                    .filter(f -> f.getPricePerLitre() != null)
                    .count();

            if (validCount == 0) {
                continue;
            }

            BigDecimal average = totalPrice.divide(
                    BigDecimal.valueOf(validCount),
                    2,
                    RoundingMode.HALF_UP
            );

            for (FuelRecord fuel : group) {

                BigDecimal price = fuel.getPricePerLitre();
                BigDecimal quantity = fuel.getQuantityLitres();
                BigDecimal totalCost = fuel.getTotalCost();

                if (price == null || quantity == null) {
                    continue;
                }

                BigDecimal threshold = average.multiply(
                        new BigDecimal("1.15"));

                if (price.compareTo(threshold) > 0) {

                    BigDecimal excess = price.subtract(average)
                            .multiply(quantity);

                    saveAnomaly(
                            "FUEL_PRICE_ANOMALY",
                            "MEDIUM",
                            "Fuel price is above the recorded average",

                            fuel.getFuelType()
                                    + " price is Rs. " + price
                                    + " per litre, compared with the recorded average of Rs. "
                                    + average + ".",

                            fuel.getShipmentCode(),
                            fuel.getVehicleNumber(),

                            average.multiply(quantity),
                            totalCost,
                            excess,

                            "Review fuel purchase records and compare station prices."
                    );

                    detected++;
                }
            }
        }

        // 4. DUPLICATE OPERATIONAL EXPENSE DETECTION
        List<OperationalExpense> expenses =
                operationalRepository.findAll();

        Set<String> seenExpenses = new HashSet<>();

        for (OperationalExpense expense : expenses) {

            String key = String.join("|",
                    String.valueOf(expense.getExpenseCategory()),
                    String.valueOf(expense.getExpenseName()),
                    String.valueOf(expense.getShipmentCode()),
                    String.valueOf(expense.getExpenseDate()),
                    String.valueOf(expense.getAmount())
            ).toLowerCase();

            if (!seenExpenses.add(key)) {

                saveAnomaly(
                        "POSSIBLE_DUPLICATE_EXPENSE",
                        "HIGH",
                        "Possible duplicate operational expense",

                        "A matching expense entry was found for "
                                + expense.getExpenseName()
                                + " on " + expense.getExpenseDate()
                                + " with amount Rs. "
                                + expense.getAmount() + ".",

                        expense.getShipmentCode(),
                        expense.getVehicleNumber(),

                        BigDecimal.ZERO,
                        expense.getAmount(),
                        expense.getAmount(),

                        "Verify the original receipt before approving or paying this entry."
                );

                detected++;
            }
        }

        // SCAN RESULT
        Map<String, Object> result = new LinkedHashMap<>();

        result.put("project", "LOGIWISE");
        result.put("scanStatus", "COMPLETED");
        result.put("anomaliesDetected", detected);

        result.put("message",
                detected + " potential cost anomalies detected.");

        result.put("results", anomalyRepository.findAll());

        return result;
    }

    // SAVE DETECTED ANOMALY
    private void saveAnomaly(
            String type,
            String severity,
            String title,
            String explanation,
            String shipmentCode,
            String vehicleNumber,
            BigDecimal expected,
            BigDecimal actual,
            BigDecimal excess,
            String recommendation) {

        CostAnomaly anomaly = new CostAnomaly();

        anomaly.setAnomalyType(type);
        anomaly.setSeverity(severity);
        anomaly.setTitle(title);
        anomaly.setExplanation(explanation);
        anomaly.setShipmentCode(shipmentCode);
        anomaly.setVehicleNumber(vehicleNumber);

        anomaly.setExpectedAmount(expected);
        anomaly.setActualAmount(actual);
        anomaly.setExcessAmount(excess);

        anomaly.setRecommendation(recommendation);

        anomalyRepository.save(anomaly);
    }
}
