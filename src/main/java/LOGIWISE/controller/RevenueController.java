
package LOGIWISE.controller;

import LOGIWISE.entity.Revenue;
import LOGIWISE.repository.RevenueRepository;
import LOGIWISE.repository.ShipmentRepository;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/revenues")
@CrossOrigin(origins = "*")
public class RevenueController {

    private final RevenueRepository revenueRepository;
    private final ShipmentRepository shipmentRepository;

    public RevenueController(
            RevenueRepository revenueRepository,
            ShipmentRepository shipmentRepository) {
        this.revenueRepository = revenueRepository;
        this.shipmentRepository = shipmentRepository;
    }

    @GetMapping
    public List<Revenue> getAllRevenues() {
        return revenueRepository.findAll();
    }

    @GetMapping("/{id}")
    public Revenue getRevenueById(@PathVariable Long id) {
        return revenueRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Revenue record not found."));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Revenue createRevenue(@RequestBody Revenue revenue) {
        validateRevenue(revenue);

        if (revenueRepository.findAll().stream().anyMatch(r ->
                r.getRevenueCode().equalsIgnoreCase(revenue.getRevenueCode()))) {
            throw new IllegalArgumentException("Revenue code already exists.");
        }

        return revenueRepository.save(calculate(revenue));
    }

    @PutMapping("/{id}")
    public Revenue updateRevenue(
            @PathVariable Long id,
            @RequestBody Revenue updated) {

        Revenue existing = getRevenueById(id);
        validateRevenue(updated);

        boolean duplicate = revenueRepository.findAll().stream().anyMatch(r ->
                !r.getId().equals(id)
                && r.getRevenueCode().equalsIgnoreCase(updated.getRevenueCode()));

        if (duplicate) {
            throw new IllegalArgumentException("Revenue code already exists.");
        }

        updated.setId(id);
        updated.setCreatedAt(existing.getCreatedAt());

        return revenueRepository.save(calculate(updated));
    }

    @DeleteMapping("/{id}")
    public Map<String, String> deleteRevenue(@PathVariable Long id) {
        Revenue revenue = getRevenueById(id);
        revenueRepository.delete(revenue);
        return Map.of("message", "Revenue record deleted successfully.");
    }

    private void validateRevenue(Revenue revenue) {

        if (revenue.getRevenueCode() == null
                || revenue.getRevenueCode().isBlank()) {
            throw new IllegalArgumentException("Revenue code is required.");
        }

        if (revenue.getShipmentCode() == null
                || revenue.getShipmentCode().isBlank()) {
            throw new IllegalArgumentException("Shipment code is required.");
        }

        if (!shipmentRepository.findByShipmentCode(
                revenue.getShipmentCode()).isPresent()) {
            throw new IllegalArgumentException("Shipment code does not exist.");
        }

        if (revenue.getRevenueAmount() == null
                || revenue.getRevenueAmount() <= 0) {
            throw new IllegalArgumentException("Revenue must be greater than zero.");
        }

        if (revenue.getLogisticsCost() == null
                || revenue.getLogisticsCost() < 0
                || revenue.getOtherCost() == null
                || revenue.getOtherCost() < 0) {
            throw new IllegalArgumentException("Costs cannot be negative.");
        }

        if (revenue.getRevenueDate() == null) {
            throw new IllegalArgumentException("Revenue date is required.");
        }
    }

    private Revenue calculate(Revenue revenue) {

        double totalCost =
                revenue.getLogisticsCost() + revenue.getOtherCost();

        double profit = revenue.getRevenueAmount() - totalCost;

        double margin =
                (profit / revenue.getRevenueAmount()) * 100.0;

        revenue.setTotalCost(totalCost);
        revenue.setProfit(profit);
        revenue.setProfitMargin(margin);

        return revenue;
    }
}
