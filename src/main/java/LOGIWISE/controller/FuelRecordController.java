
package LOGIWISE.controller;

import LOGIWISE.entity.FuelRecord;
import LOGIWISE.repository.FuelRecordRepository;
import LOGIWISE.repository.ShipmentRepository;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/fuel-records")
@CrossOrigin(origins = "*")
public class FuelRecordController {

    private final FuelRecordRepository fuelRepository;
    private final ShipmentRepository shipmentRepository;

    public FuelRecordController(
            FuelRecordRepository fuelRepository,
            ShipmentRepository shipmentRepository) {
        this.fuelRepository = fuelRepository;
        this.shipmentRepository = shipmentRepository;
    }

    @GetMapping
    public List<FuelRecord> getAllRecords() {
        return fuelRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<FuelRecord> getRecord(@PathVariable Long id) {
        return fuelRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> createRecord(@RequestBody FuelRecord record) {
        String error = validate(record);

        if (error != null) {
            return ResponseEntity.badRequest().body(error);
        }

        if (shipmentRepository.findByShipmentCode(
                record.getShipmentCode().trim()).isEmpty()) {
            return ResponseEntity.badRequest()
                    .body("Shipment code does not exist.");
        }

        calculateTotal(record);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(fuelRepository.save(record));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateRecord(
            @PathVariable Long id,
            @RequestBody FuelRecord updated) {

        return fuelRepository.findById(id)
                .map(existing -> {
                    String error = validate(updated);

                    if (error != null) {
                        return ResponseEntity.badRequest()
                                .body((Object) error);
                    }

                    if (shipmentRepository.findByShipmentCode(
                            updated.getShipmentCode().trim()).isEmpty()) {
                        return ResponseEntity.badRequest()
                                .body((Object) "Shipment code does not exist.");
                    }

                    existing.setShipmentCode(updated.getShipmentCode());
                    existing.setVehicleNumber(updated.getVehicleNumber());
                    existing.setFuelType(updated.getFuelType());
                    existing.setQuantityLitres(updated.getQuantityLitres());
                    existing.setPricePerLitre(updated.getPricePerLitre());
                    existing.setFuelDate(updated.getFuelDate());
                    existing.setFuelStation(updated.getFuelStation());
                    existing.setOdometerReading(updated.getOdometerReading());

                    calculateTotal(existing);

                    return ResponseEntity.ok(
                            (Object) fuelRepository.save(existing));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRecord(@PathVariable Long id) {
        if (!fuelRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        fuelRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    private void calculateTotal(FuelRecord record) {
        BigDecimal total = record.getQuantityLitres()
                .multiply(record.getPricePerLitre());

        record.setTotalCost(total);
    }

    private String validate(FuelRecord record) {
        if (record.getShipmentCode() == null
                || record.getShipmentCode().isBlank())
            return "Shipment code is required.";

        if (record.getVehicleNumber() == null
                || record.getVehicleNumber().isBlank())
            return "Vehicle number is required.";

        if (record.getFuelType() == null
                || record.getFuelType().isBlank())
            return "Fuel type is required.";

        if (record.getQuantityLitres() == null
                || record.getQuantityLitres().compareTo(BigDecimal.ZERO) <= 0)
            return "Fuel quantity must be greater than zero.";

        if (record.getPricePerLitre() == null
                || record.getPricePerLitre().compareTo(BigDecimal.ZERO) <= 0)
            return "Price per litre must be greater than zero.";

        if (record.getFuelDate() == null)
            return "Fuel date is required.";

        return null;
    }
}
