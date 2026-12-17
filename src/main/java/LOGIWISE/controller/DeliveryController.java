
package LOGIWISE.controller;

import LOGIWISE.entity.Delivery;
import LOGIWISE.repository.DeliveryRepository;
import LOGIWISE.repository.ShipmentRepository;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.temporal.ChronoUnit;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/deliveries")
@CrossOrigin(origins = "*")
public class DeliveryController {

    private final DeliveryRepository deliveryRepository;
    private final ShipmentRepository shipmentRepository;

    public DeliveryController(
            DeliveryRepository deliveryRepository,
            ShipmentRepository shipmentRepository) {
        this.deliveryRepository = deliveryRepository;
        this.shipmentRepository = shipmentRepository;
    }

    @GetMapping
    public List<Delivery> getAllDeliveries() {
        return deliveryRepository.findAll();
    }

    @GetMapping("/{id}")
    public Delivery getDeliveryById(@PathVariable Long id) {
        return deliveryRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Delivery not found: " + id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Delivery createDelivery(@RequestBody Delivery delivery) {

        validateDelivery(delivery);

        if (deliveryRepository.findAll().stream()
                .anyMatch(d -> d.getDeliveryCode()
                        .equalsIgnoreCase(delivery.getDeliveryCode()))) {
            throw new IllegalArgumentException("Delivery code already exists.");
        }

        return deliveryRepository.save(calculateDelivery(delivery));
    }

    @PutMapping("/{id}")
    public Delivery updateDelivery(
            @PathVariable Long id,
            @RequestBody Delivery updatedDelivery) {

        Delivery existing = getDeliveryById(id);

        validateDelivery(updatedDelivery);

        boolean duplicate = deliveryRepository.findAll().stream()
                .anyMatch(d -> !d.getId().equals(id)
                        && d.getDeliveryCode().equalsIgnoreCase(
                                updatedDelivery.getDeliveryCode()));

        if (duplicate) {
            throw new IllegalArgumentException("Delivery code already exists.");
        }

        updatedDelivery.setId(id);
        updatedDelivery.setCreatedAt(existing.getCreatedAt());

        return deliveryRepository.save(calculateDelivery(updatedDelivery));
    }

    @DeleteMapping("/{id}")
    public Map<String, String> deleteDelivery(@PathVariable Long id) {

        Delivery delivery = getDeliveryById(id);
        deliveryRepository.delete(delivery);

        Map<String, String> response = new LinkedHashMap<>();
        response.put("message", "Delivery deleted successfully.");
        return response;
    }

    private void validateDelivery(Delivery delivery) {

        if (delivery.getDeliveryCode() == null
                || delivery.getDeliveryCode().isBlank()) {
            throw new IllegalArgumentException("Delivery code is required.");
        }

        if (delivery.getShipmentCode() == null
                || delivery.getShipmentCode().isBlank()) {
            throw new IllegalArgumentException("Shipment code is required.");
        }

        if (!shipmentRepository.findByShipmentCode(
                delivery.getShipmentCode()).isPresent()) {
            throw new IllegalArgumentException("Shipment code does not exist.");
        }

        if (delivery.getExpectedDeliveryDate() == null
                || delivery.getDispatchDate() == null) {
            throw new IllegalArgumentException(
                    "Dispatch date and expected delivery date are required.");
        }

        if (delivery.getExpectedDeliveryDate()
                .isBefore(delivery.getDispatchDate())) {
            throw new IllegalArgumentException(
                    "Expected delivery date cannot be before dispatch date.");
        }

        if (delivery.getDistanceKm() == null || delivery.getDistanceKm() < 0
                || delivery.getDeliveryCost() == null
                || delivery.getDeliveryCost() < 0) {
            throw new IllegalArgumentException(
                    "Distance and delivery cost cannot be negative.");
        }
    }

    private Delivery calculateDelivery(Delivery delivery) {

        if (delivery.getActualDeliveryDate() != null) {

            long delayDays = ChronoUnit.DAYS.between(
                    delivery.getExpectedDeliveryDate(),
                    delivery.getActualDeliveryDate());

            delivery.setDelayHours(Math.max(0, delayDays * 24.0));

            if (delayDays > 0) {
                delivery.setDeliveryStatus("DELAYED");
            } else {
                delivery.setDeliveryStatus("ON_TIME");
            }
        } else {
            delivery.setDelayHours(0.0);

            if (delivery.getDeliveryStatus() == null
                    || delivery.getDeliveryStatus().isBlank()) {
                delivery.setDeliveryStatus("IN_TRANSIT");
            }
        }

        return delivery;
    }
}
