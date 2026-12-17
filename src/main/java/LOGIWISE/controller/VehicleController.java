
package LOGIWISE.controller;

import LOGIWISE.entity.Vehicle;
import LOGIWISE.repository.VehicleRepository;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/vehicles")
public class VehicleController {

    private final VehicleRepository vehicleRepository;

    public VehicleController(VehicleRepository vehicleRepository) {
        this.vehicleRepository = vehicleRepository;
    }

    @GetMapping
    public ResponseEntity<List<Vehicle>> getAllVehicles() {
        return ResponseEntity.ok(vehicleRepository.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getVehicle(@PathVariable Long id) {
        return vehicleRepository.findById(id)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> createVehicle(@RequestBody Vehicle vehicle) {

        String error = validate(vehicle);

        if (error != null) {
            return ResponseEntity.badRequest().body(error);
        }

        vehicle.setVehicleNumber(vehicle.getVehicleNumber().trim());

        Optional<Vehicle> duplicate =
                vehicleRepository.findByVehicleNumberIgnoreCase(
                        vehicle.getVehicleNumber());

        if (duplicate.isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("Vehicle number already exists.");
        }

        applyDefaults(vehicle);

        Vehicle saved = vehicleRepository.save(vehicle);

        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateVehicle(
            @PathVariable Long id,
            @RequestBody Vehicle updated) {

        Optional<Vehicle> optional = vehicleRepository.findById(id);

        if (optional.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        String error = validate(updated);

        if (error != null) {
            return ResponseEntity.badRequest().body(error);
        }

        updated.setVehicleNumber(updated.getVehicleNumber().trim());

        Optional<Vehicle> duplicate =
                vehicleRepository.findByVehicleNumberIgnoreCase(
                        updated.getVehicleNumber());

        if (duplicate.isPresent()
                && !duplicate.get().getId().equals(id)) {

            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("Another vehicle already uses this vehicle number.");
        }

        Vehicle existing = optional.get();

        existing.setVehicleNumber(updated.getVehicleNumber());
        existing.setVehicleType(updated.getVehicleType().trim());
        existing.setManufacturer(updated.getManufacturer());
        existing.setModel(updated.getModel());
        existing.setFuelType(updated.getFuelType());
        existing.setMileageKmPerLitre(updated.getMileageKmPerLitre());
        existing.setTotalDistanceKm(
                updated.getTotalDistanceKm() == null
                        ? 0.0 : updated.getTotalDistanceKm());

        existing.setPurchaseCost(
                updated.getPurchaseCost() == null
                        ? BigDecimal.ZERO : updated.getPurchaseCost());

        existing.setMaintenanceCost(
                updated.getMaintenanceCost() == null
                        ? BigDecimal.ZERO : updated.getMaintenanceCost());

        existing.setInsuranceCost(
                updated.getInsuranceCost() == null
                        ? BigDecimal.ZERO : updated.getInsuranceCost());

        existing.setVehicleStatus(
                updated.getVehicleStatus() == null
                        || updated.getVehicleStatus().isBlank()
                        ? "ACTIVE" : updated.getVehicleStatus());

        return ResponseEntity.ok(vehicleRepository.save(existing));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteVehicle(@PathVariable Long id) {

        if (!vehicleRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        vehicleRepository.deleteById(id);

        return ResponseEntity.noContent().build();
    }

    private String validate(Vehicle vehicle) {

        if (vehicle.getVehicleNumber() == null
                || vehicle.getVehicleNumber().isBlank()) {
            return "Vehicle number is required.";
        }

        if (vehicle.getVehicleType() == null
                || vehicle.getVehicleType().isBlank()) {
            return "Vehicle type is required.";
        }

        if (vehicle.getMileageKmPerLitre() != null
                && vehicle.getMileageKmPerLitre() <= 0) {
            return "Mileage must be greater than zero.";
        }

        if (vehicle.getTotalDistanceKm() != null
                && vehicle.getTotalDistanceKm() < 0) {
            return "Total distance cannot be negative.";
        }

        if (isNegative(vehicle.getPurchaseCost())
                || isNegative(vehicle.getMaintenanceCost())
                || isNegative(vehicle.getInsuranceCost())) {
            return "Vehicle costs cannot be negative.";
        }

        return null;
    }

    private boolean isNegative(BigDecimal value) {
        return value != null
                && value.compareTo(BigDecimal.ZERO) < 0;
    }

    private void applyDefaults(Vehicle vehicle) {

        if (vehicle.getPurchaseCost() == null) {
            vehicle.setPurchaseCost(BigDecimal.ZERO);
        }

        if (vehicle.getMaintenanceCost() == null) {
            vehicle.setMaintenanceCost(BigDecimal.ZERO);
        }

        if (vehicle.getInsuranceCost() == null) {
            vehicle.setInsuranceCost(BigDecimal.ZERO);
        }

        if (vehicle.getTotalDistanceKm() == null) {
            vehicle.setTotalDistanceKm(0.0);
        }

        if (vehicle.getVehicleStatus() == null
                || vehicle.getVehicleStatus().isBlank()) {
            vehicle.setVehicleStatus("ACTIVE");
        }
    }
}
