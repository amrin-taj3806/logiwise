
package LOGIWISE.service;

import LOGIWISE.entity.Shipment;
import LOGIWISE.repository.ShipmentRepository;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
public class ShipmentPredictionService {

    private final ShipmentRepository shipmentRepository;

    public ShipmentPredictionService(
            ShipmentRepository shipmentRepository) {
        this.shipmentRepository = shipmentRepository;
    }

    public BigDecimal predictShipmentCost(
            double distanceKm,
            double weightKg) {

        if (distanceKm <= 0 || weightKg < 0) {
            throw new IllegalArgumentException(
                    "Distance must be positive and weight cannot be negative."
            );
        }

        List<Shipment> shipments =
                shipmentRepository.findAll();

        double totalActualCost = 0;
        double totalDistance = 0;
        double totalWeight = 0;
        int validRecords = 0;

        for (Shipment shipment : shipments) {

            if (shipment.getActualCost() == null
                    || shipment.getDistanceKm() <= 0
                    || shipment.getWeightKg() < 0) {
                continue;
            }

            totalActualCost +=
                    shipment.getActualCost().doubleValue();

            totalDistance += shipment.getDistanceKm();
            totalWeight += shipment.getWeightKg();

            validRecords++;
        }

        // Fallback estimate when historical data is unavailable
        if (validRecords == 0 || totalDistance <= 0) {
            return BigDecimal.valueOf(
                    distanceKm * 25 + weightKg * 2
            ).setScale(2, RoundingMode.HALF_UP);
        }

        // Historical average cost per kilometre
        double costPerKm =
                totalActualCost / totalDistance;

        // Historical average cost per kilogram
        double costPerKg =
                totalActualCost / Math.max(totalWeight, 1);

        // Weighted cost estimate
        double predictedCost =
                (distanceKm * costPerKm * 0.75)
                + (weightKg * costPerKg * 0.25);

        return BigDecimal.valueOf(predictedCost)
                .setScale(2, RoundingMode.HALF_UP);
    }
}
