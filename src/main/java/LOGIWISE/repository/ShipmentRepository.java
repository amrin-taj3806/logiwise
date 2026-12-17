
package LOGIWISE.repository;

import LOGIWISE.entity.Shipment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ShipmentRepository extends JpaRepository<Shipment, Long> {

    Optional<Shipment> findByShipmentCode(String shipmentCode);

    List<Shipment> findByOriginIgnoreCase(String origin);

    List<Shipment> findByDestinationIgnoreCase(String destination);

    List<Shipment> findByStatusIgnoreCase(String status);

    // Shipments created by a sender or assigned to a receiver
    List<Shipment> findBySender_EmailIgnoreCaseOrReceiver_EmailIgnoreCase(
            String senderEmail,
            String receiverEmail
    );

    // Find a shipment belonging to a particular sender
    Optional<Shipment> findByShipmentCodeAndSender_EmailIgnoreCase(
            String shipmentCode,
            String senderEmail
    );
}
