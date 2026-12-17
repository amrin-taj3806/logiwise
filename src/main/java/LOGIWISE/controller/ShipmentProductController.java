
package LOGIWISE.controller;

import LOGIWISE.entity.Shipment;
import LOGIWISE.entity.ShipmentProduct;
import LOGIWISE.repository.ShipmentProductRepository;
import LOGIWISE.repository.ShipmentRepository;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/shipments/{shipmentCode}/products")
public class ShipmentProductController {

    private final ShipmentRepository shipmentRepository;
    private final ShipmentProductRepository productRepository;

    public ShipmentProductController(
            ShipmentRepository shipmentRepository,
            ShipmentProductRepository productRepository) {

        this.shipmentRepository = shipmentRepository;
        this.productRepository = productRepository;
    }

    // ==========================================
    // PRODUCT REQUEST DTO
    // ==========================================

    public record ProductRequest(

            @NotBlank
            @Size(max = 150)
            String productName,

            @Size(max = 100)
            String category,

            @Size(max = 1000)
            String description,

            @NotNull
            @Min(1)
            Integer quantity,

            @NotNull
            @DecimalMin("0.01")
            Double weightKg,

            @Size(max = 50)
            String packageType,

            @DecimalMin("0.0")
            BigDecimal declaredValue,

            @Size(max = 100)
            String handlingInstructions

    ) {}

    // ==========================================
    // SAFE PRODUCT RESPONSE DTO
    // ==========================================

    public record ProductResponse(

            Long id,
            String productName,
            String category,
            String description,
            Integer quantity,
            Double weightKg,
            String packageType,
            BigDecimal declaredValue,
            String handlingInstructions

    ) {}

    // ==========================================
    // ADMIN CHECK
    // ==========================================

    private boolean isAdmin(Authentication authentication) {

        return authentication != null
                && authentication.getAuthorities()
                .stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN"));
    }

    // ==========================================
    // CHECK SHIPMENT PARTICIPANT
    // ==========================================

    private boolean isParticipant(
            Shipment shipment,
            Authentication authentication) {

        if (authentication == null) {
            return false;
        }

        String email = authentication.getName();

        boolean isSender =
                shipment.getSender() != null
                && shipment.getSender().getEmail()
                .equalsIgnoreCase(email);

        boolean isReceiver =
                shipment.getReceiver() != null
                && shipment.getReceiver().getEmail()
                .equalsIgnoreCase(email);

        return isSender || isReceiver;
    }

    // ==========================================
    // CHECK SENDER
    // ==========================================

    private boolean isSender(
            Shipment shipment,
            Authentication authentication) {

        if (authentication == null || shipment.getSender() == null) {
            return false;
        }

        return shipment.getSender().getEmail()
                .equalsIgnoreCase(authentication.getName());
    }

    // ==========================================
    // CONVERT ENTITY TO RESPONSE DTO
    // ==========================================

    private ProductResponse toResponse(ShipmentProduct product) {

        return new ProductResponse(
                product.getId(),
                product.getProductName(),
                product.getCategory(),
                product.getDescription(),
                product.getQuantity(),
                product.getWeightKg(),
                product.getPackageType(),
                product.getDeclaredValue(),
                product.getHandlingInstructions()
        );
    }

    // ==========================================
    // ADD PRODUCT
    // SENDER OR ADMIN ONLY
    // ==========================================

    @PostMapping
    @Transactional
    public ResponseEntity<?> addProduct(
            @PathVariable String shipmentCode,
            @Valid @RequestBody ProductRequest request,
            Authentication authentication) {

        Shipment shipment = shipmentRepository
                .findByShipmentCode(shipmentCode)
                .orElse(null);

        if (shipment == null) {

            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of(
                            "message",
                            "Shipment not found."
                    ));
        }

        boolean allowed =
                isAdmin(authentication)
                || isSender(shipment, authentication);

        if (!allowed) {

            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of(
                            "message",
                            "Only the shipment sender or admin can add products."
                    ));
        }

        ShipmentProduct product = new ShipmentProduct();

        product.setShipment(shipment);
        product.setProductName(request.productName().trim());
        product.setCategory(request.category());
        product.setDescription(request.description());
        product.setQuantity(request.quantity());
        product.setWeightKg(request.weightKg());
        product.setPackageType(request.packageType());
        product.setDeclaredValue(request.declaredValue());
        product.setHandlingInstructions(request.handlingInstructions());

        ShipmentProduct savedProduct =
                productRepository.save(product);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of(
                        "message", "Product added successfully.",
                        "product", toResponse(savedProduct)
                ));
    }

    // ==========================================
    // VIEW PRODUCTS
    // SENDER, RECEIVER OR ADMIN
    // ==========================================

    @GetMapping
    @Transactional(readOnly = true)
    public ResponseEntity<?> getProducts(
            @PathVariable String shipmentCode,
            Authentication authentication) {

        Shipment shipment = shipmentRepository
                .findByShipmentCode(shipmentCode)
                .orElse(null);

        if (shipment == null) {

            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of(
                            "message",
                            "Shipment not found."
                    ));
        }

        boolean allowed =
                isAdmin(authentication)
                || isParticipant(shipment, authentication);

        if (!allowed) {

            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of(
                            "message",
                            "You are not authorized to view these products."
                    ));
        }

        List<ProductResponse> products =
                productRepository
                        .findByShipmentShipmentCode(shipmentCode)
                        .stream()
                        .map(this::toResponse)
                        .toList();

        return ResponseEntity.ok(products);
    }
}
