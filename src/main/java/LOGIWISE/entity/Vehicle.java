
package LOGIWISE.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "vehicles")
public class Vehicle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String vehicleNumber;

    @Column(nullable = false)
    private String vehicleType;

    private String model;
    private String manufacturer;
    private String fuelType;

    private Double mileageKmPerLitre;
    private Double totalDistanceKm;

    @Column(precision = 12, scale = 2)
    private BigDecimal purchaseCost;

    @Column(precision = 12, scale = 2)
    private BigDecimal maintenanceCost;

    @Column(precision = 12, scale = 2)
    private BigDecimal insuranceCost;

    private String vehicleStatus;

    private LocalDateTime createdAt;

    @PrePersist
    public void onCreate() {
        createdAt = LocalDateTime.now();

        if (vehicleStatus == null || vehicleStatus.isBlank()) {
            vehicleStatus = "ACTIVE";
        }

        if (purchaseCost == null) {
            purchaseCost = BigDecimal.ZERO;
        }

        if (maintenanceCost == null) {
            maintenanceCost = BigDecimal.ZERO;
        }

        if (insuranceCost == null) {
            insuranceCost = BigDecimal.ZERO;
        }

        if (totalDistanceKm == null) {
            totalDistanceKm = 0.0;
        }
    }

    public Long getId() {
        return id;
    }

    public String getVehicleNumber() {
        return vehicleNumber;
    }

    public void setVehicleNumber(String vehicleNumber) {
        this.vehicleNumber = vehicleNumber;
    }

    public String getVehicleType() {
        return vehicleType;
    }

    public void setVehicleType(String vehicleType) {
        this.vehicleType = vehicleType;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public String getManufacturer() {
        return manufacturer;
    }

    public void setManufacturer(String manufacturer) {
        this.manufacturer = manufacturer;
    }

    public String getFuelType() {
        return fuelType;
    }

    public void setFuelType(String fuelType) {
        this.fuelType = fuelType;
    }

    public Double getMileageKmPerLitre() {
        return mileageKmPerLitre;
    }

    public void setMileageKmPerLitre(Double mileageKmPerLitre) {
        this.mileageKmPerLitre = mileageKmPerLitre;
    }

    public Double getTotalDistanceKm() {
        return totalDistanceKm;
    }

    public void setTotalDistanceKm(Double totalDistanceKm) {
        this.totalDistanceKm = totalDistanceKm;
    }

    public BigDecimal getPurchaseCost() {
        return purchaseCost;
    }

    public void setPurchaseCost(BigDecimal purchaseCost) {
        this.purchaseCost = purchaseCost;
    }

    public BigDecimal getMaintenanceCost() {
        return maintenanceCost;
    }

    public void setMaintenanceCost(BigDecimal maintenanceCost) {
        this.maintenanceCost = maintenanceCost;
    }

    public BigDecimal getInsuranceCost() {
        return insuranceCost;
    }

    public void setInsuranceCost(BigDecimal insuranceCost) {
        this.insuranceCost = insuranceCost;
    }

    public String getVehicleStatus() {
        return vehicleStatus;
    }

    public void setVehicleStatus(String vehicleStatus) {
        this.vehicleStatus = vehicleStatus;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
