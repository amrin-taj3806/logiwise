
package LOGIWISE.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "revenues")
public class Revenue {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String revenueCode;

    @Column(nullable = false)
    private String shipmentCode;

    private String customerName;

    private String origin;

    private String destination;

    private Double revenueAmount;

    private Double logisticsCost;

    private Double otherCost;

    private Double totalCost;

    private Double profit;

    private Double profitMargin;

    private LocalDate revenueDate;

    private String paymentStatus;

    private String remarks;

    private LocalDateTime createdAt;

    @PrePersist
    public void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getRevenueCode() { return revenueCode; }
    public void setRevenueCode(String revenueCode) { this.revenueCode = revenueCode; }

    public String getShipmentCode() { return shipmentCode; }
    public void setShipmentCode(String shipmentCode) { this.shipmentCode = shipmentCode; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public String getOrigin() { return origin; }
    public void setOrigin(String origin) { this.origin = origin; }

    public String getDestination() { return destination; }
    public void setDestination(String destination) { this.destination = destination; }

    public Double getRevenueAmount() { return revenueAmount; }
    public void setRevenueAmount(Double revenueAmount) { this.revenueAmount = revenueAmount; }

    public Double getLogisticsCost() { return logisticsCost; }
    public void setLogisticsCost(Double logisticsCost) { this.logisticsCost = logisticsCost; }

    public Double getOtherCost() { return otherCost; }
    public void setOtherCost(Double otherCost) { this.otherCost = otherCost; }

    public Double getTotalCost() { return totalCost; }
    public void setTotalCost(Double totalCost) { this.totalCost = totalCost; }

    public Double getProfit() { return profit; }
    public void setProfit(Double profit) { this.profit = profit; }

    public Double getProfitMargin() { return profitMargin; }
    public void setProfitMargin(Double profitMargin) { this.profitMargin = profitMargin; }

    public LocalDate getRevenueDate() { return revenueDate; }
    public void setRevenueDate(LocalDate revenueDate) { this.revenueDate = revenueDate; }

    public String getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }

    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
