
package LOGIWISE.controller;

import LOGIWISE.entity.Driver;
import LOGIWISE.repository.DriverRepository;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/drivers")
@CrossOrigin(origins = "*")
public class DriverController {

    private final DriverRepository driverRepository;

    public DriverController(DriverRepository driverRepository) {
        this.driverRepository = driverRepository;
    }

    @GetMapping
    public List<Driver> getAllDrivers() {
        return driverRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Driver> getDriver(@PathVariable Long id) {
        return driverRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> createDriver(@RequestBody Driver driver) {

        String error = validate(driver);

        if (error != null) {
            return ResponseEntity.badRequest().body(error);
        }

        String code = driver.getDriverCode().trim();

        if (driverRepository.findByDriverCodeIgnoreCase(code).isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("Driver code already exists.");
        }

        driver.setDriverCode(code);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(driverRepository.save(driver));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateDriver(
            @PathVariable Long id,
            @RequestBody Driver updated) {

        return driverRepository.findById(id)
                .map(existing -> {

                    String error = validate(updated);

                    if (error != null) {
                        return ResponseEntity.badRequest().body((Object) error);
                    }

                    String code = updated.getDriverCode().trim();

                    boolean duplicate = driverRepository
                            .findByDriverCodeIgnoreCase(code)
                            .filter(found -> !found.getId().equals(id))
                            .isPresent();

                    if (duplicate) {
                        return ResponseEntity.status(HttpStatus.CONFLICT)
                                .body("Driver code already exists.");
                    }

                    existing.setDriverCode(code);
                    existing.setDriverName(updated.getDriverName().trim());
                    existing.setPhoneNumber(updated.getPhoneNumber());
                    existing.setLicenseNumber(updated.getLicenseNumber());
                    existing.setLicenseType(updated.getLicenseType());
                    existing.setJoiningDate(updated.getJoiningDate());
                    existing.setMonthlySalary(updated.getMonthlySalary());
                    existing.setAllowance(updated.getAllowance());
                    existing.setBonus(updated.getBonus());
                    existing.setTotalDeliveries(updated.getTotalDeliveries());
                    existing.setTotalDistanceKm(updated.getTotalDistanceKm());
                    existing.setDriverStatus(updated.getDriverStatus());

                    return ResponseEntity.ok(
                            (Object) driverRepository.save(existing));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDriver(@PathVariable Long id) {

        if (!driverRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        driverRepository.deleteById(id);

        return ResponseEntity.noContent().build();
    }

    private String validate(Driver driver) {

        if (driver.getDriverCode() == null
                || driver.getDriverCode().isBlank()) {
            return "Driver code is required.";
        }

        if (driver.getDriverName() == null
                || driver.getDriverName().isBlank()) {
            return "Driver name is required.";
        }

        if (isNegative(driver.getMonthlySalary())
                || isNegative(driver.getAllowance())
                || isNegative(driver.getBonus())) {
            return "Salary, allowance and bonus cannot be negative.";
        }

        if (driver.getTotalDeliveries() != null
                && driver.getTotalDeliveries() < 0) {
            return "Total deliveries cannot be negative.";
        }

        if (driver.getTotalDistanceKm() != null
                && driver.getTotalDistanceKm() < 0) {
            return "Total distance cannot be negative.";
        }

        return null;
    }

    private boolean isNegative(BigDecimal value) {
        return value != null
                && value.compareTo(BigDecimal.ZERO) < 0;
    }
}
