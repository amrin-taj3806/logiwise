
package LOGIWISE.controller;

import LOGIWISE.entity.Shipment;
import LOGIWISE.entity.User;
import LOGIWISE.repository.ShipmentRepository;
import LOGIWISE.repository.UserRepository;

import jakarta.transaction.Transactional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/shipments")
public class ShipmentController {

    private final ShipmentRepository shipmentRepository;
    private final UserRepository userRepository;

    public ShipmentController(
            ShipmentRepository shipmentRepository,
            UserRepository userRepository) {

        this.shipmentRepository = shipmentRepository;
        this.userRepository = userRepository;
    }

    // REQUEST DTO
    public record CreateShipmentRequest(
            String shipmentCode,
            String origin,
            String destination,
            Double distanceKm,
            Double weightKg,
            String status,
            Double estimatedCost,
            Double actualCost,
            String receiverEmail
    ) {}

    public record UpdateShipmentRequest(
            String shipmentCode,
            String origin,
            String destination,
            Double distanceKm,
            Double weightKg,
            String status,
            Double estimatedCost,
            Double actualCost
    ) {}

    // RESPONSE DTO
    public record ShipmentResponse(
            Long id,
            String shipmentCode,
            String origin,
            String destination,
            Double distanceKm,
            Double weightKg,
            String status,
            Double estimatedCost,
            Double actualCost,
            String senderName,
            String senderEmail,
            String receiverName,
            String receiverEmail,
            LocalDateTime createdAt
    ) {}

    // ROLE CHECK
    private boolean isAdmin(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
    }

    private boolean isParticipant(
            Shipment shipment,
            String email) {

        boolean sender = shipment.getSender() != null
                && shipment.getSender().getEmail()
                .equalsIgnoreCase(email);

        boolean receiver = shipment.getReceiver() != null
                && shipment.getReceiver().getEmail()
                .equalsIgnoreCase(email);

        return sender || receiver;
    }

    private boolean isSenderOrAdmin(
            Shipment shipment,
            Authentication authentication) {

        if (isAdmin(authentication)) {
            return true;
        }

        return shipment.getSender() != null
                && shipment.getSender().getEmail()
                .equalsIgnoreCase(authentication.getName());
    }

    // CONVERT ENTITY TO RESPONSE
    private ShipmentResponse toResponse(Shipment shipment) {

        User sender = shipment.getSender();
        User receiver = shipment.getReceiver();

        return new ShipmentResponse(
                shipment.getId(),
                shipment.getShipmentCode(),
                shipment.getOrigin(),
                shipment.getDestination(),
                shipment.getDistanceKm(),
                shipment.getWeightKg(),
                shipment.getStatus(),
                shipment.getEstimatedCost(),
                shipment.getActualCost(),
                sender != null ? sender.getFullName() : null,
                sender != null ? sender.getEmail() : null,
                receiver != null ? receiver.getFullName() : null,
                receiver != null ? receiver.getEmail() : null,
                shipment.getCreatedAt()
        );
    }

    // GET SHIPMENTS BELONGING TO LOGGED-IN USER
    @GetMapping
    @Transactional
    public ResponseEntity<List<ShipmentResponse>> getAllShipments(
            Authentication authentication) {

        List<Shipment> shipments;

        if (isAdmin(authentication)) {
            shipments = shipmentRepository.findAll();
        } else {
            String email = authentication.getName();

            shipments =
                    shipmentRepository
                    .findBySender_EmailIgnoreCaseOrReceiver_EmailIgnoreCase(
                            email, email);
        }

        List<ShipmentResponse> response = shipments.stream()
                .map(this::toResponse)
                .toList();

        return ResponseEntity.ok(response);
    }

    // GET SHIPMENT BY ID
    @GetMapping("/{id}")
    @Transactional
    public ResponseEntity<?> getShipmentById(
            @PathVariable Long id,
            Authentication authentication) {

        Optional<Shipment> optional =
                shipmentRepository.findById(id);

        if (optional.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Shipment shipment = optional.get();

        if (!isAdmin(authentication)
                && !isParticipant(shipment, authentication.getName())) {

            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("You are not authorized to view this shipment.");
        }

        return ResponseEntity.ok(toResponse(shipment));
    }

    // CREATE SHIPMENT
    @PostMapping
    @Transactional
    public ResponseEntity<?> createShipment(
            @RequestBody CreateShipmentRequest request,
            Authentication authentication) {

        if (request.shipmentCode() == null
                || request.shipmentCode().isBlank()) {

            return ResponseEntity.badRequest()
                    .body("Shipment code is required.");
        }

        if (request.receiverEmail() == null
                || request.receiverEmail().isBlank()) {

            return ResponseEntity.badRequest()
                    .body("Receiver email is required.");
        }

        if (shipmentRepository.findByShipmentCode(
                request.shipmentCode().trim()).isPresent()) {

            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("Shipment code already exists.");
        }

        Optional<User> senderOptional =
                userRepository.findByEmailIgnoreCase(
                        authentication.getName());

        if (senderOptional.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Sender account not found.");
        }

        Optional<User> receiverOptional =
                userRepository.findByEmailIgnoreCase(
                        request.receiverEmail().trim());

        if (receiverOptional.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body("Receiver must register for a LOGIWISE account first.");
        }

        User sender = senderOptional.get();
        User receiver = receiverOptional.get();

        if (sender.getEmail().equalsIgnoreCase(receiver.getEmail())) {
            return ResponseEntity.badRequest()
                    .body("Sender and receiver must be different accounts.");
        }

        Shipment shipment = new Shipment();

        shipment.setShipmentCode(request.shipmentCode().trim());
        shipment.setOrigin(request.origin());
        shipment.setDestination(request.destination());
        shipment.setDistanceKm(request.distanceKm());
        shipment.setWeightKg(request.weightKg());
        shipment.setStatus(
                request.status() == null || request.status().isBlank()
                        ? "PENDING" : request.status());
        shipment.setEstimatedCost(request.estimatedCost());
        shipment.setActualCost(request.actualCost());

        shipment.setSender(sender);
        shipment.setReceiver(receiver);

        Shipment saved = shipmentRepository.save(shipment);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(toResponse(saved));
    }

    // UPDATE SHIPMENT
    @PutMapping("/{id}")
    @Transactional
    public ResponseEntity<?> updateShipment(
            @PathVariable Long id,
            @RequestBody UpdateShipmentRequest request,
            Authentication authentication) {

        Optional<Shipment> optional =
                shipmentRepository.findById(id);

        if (optional.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Shipment existing = optional.get();

        if (!isSenderOrAdmin(existing, authentication)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Only the sender or administrator can update this shipment.");
        }

        if (request.shipmentCode() == null
                || request.shipmentCode().isBlank()) {

            return ResponseEntity.badRequest()
                    .body("Shipment code is required.");
        }

        Optional<Shipment> duplicate =
                shipmentRepository.findByShipmentCode(
                        request.shipmentCode().trim());

        if (duplicate.isPresent()
                && !duplicate.get().getId().equals(id)) {

            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("Shipment code already exists.");
        }

        existing.setShipmentCode(request.shipmentCode().trim());
        existing.setOrigin(request.origin());
        existing.setDestination(request.destination());
        existing.setDistanceKm(request.distanceKm());
        existing.setWeightKg(request.weightKg());
        existing.setStatus(request.status());
        existing.setEstimatedCost(request.estimatedCost());
        existing.setActualCost(request.actualCost());

        Shipment saved = shipmentRepository.save(existing);

        return ResponseEntity.ok(toResponse(saved));
    }

    // DELETE SHIPMENT
    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<?> deleteShipment(
            @PathVariable Long id,
            Authentication authentication) {

        Optional<Shipment> optional =
                shipmentRepository.findById(id);

        if (optional.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Shipment shipment = optional.get();

        if (!isSenderOrAdmin(shipment, authentication)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Only the sender or administrator can delete this shipment.");
        }

        shipmentRepository.delete(shipment);

        return ResponseEntity.noContent().build();
    }
}
