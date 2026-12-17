
package LOGIWISE.controller;

import LOGIWISE.service.ShipmentPredictionService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/predictions")
@CrossOrigin(origins = "*")
public class ShipmentPredictionController {

    private final ShipmentPredictionService predictionService;

    public ShipmentPredictionController(
            ShipmentPredictionService predictionService) {
        this.predictionService = predictionService;
    }

    @GetMapping("/shipment-cost")
    public ResponseEntity<?> predictShipmentCost(
            @RequestParam double distanceKm,
            @RequestParam double weightKg) {

        try {
            BigDecimal predictedCost =
                    predictionService.predictShipmentCost(
                            distanceKm,
                            weightKg
                    );

            return ResponseEntity.ok(
                    Map.of(
                            "success", true,
                            "predictionType", "Historical Average Estimation",
                            "distanceKm", distanceKm,
                            "weightKg", weightKg,
                            "predictedCost", predictedCost,
                            "currency", "INR"
                    )
            );

        } catch (IllegalArgumentException exception) {

            return ResponseEntity.badRequest().body(
                    Map.of(
                            "success", false,
                            "message", exception.getMessage()
                    )
            );
        }
    }
}
