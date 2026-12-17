
package LOGIWISE.repository;

import LOGIWISE.entity.Revenue;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RevenueRepository extends JpaRepository<Revenue, Long> {

    List<Revenue> findByShipmentCodeIgnoreCase(String shipmentCode);

    List<Revenue> findByPaymentStatusIgnoreCase(String paymentStatus);

    List<Revenue> findByCustomerNameContainingIgnoreCase(String customerName);

    List<Revenue> findByOriginIgnoreCase(String origin);

    List<Revenue> findByDestinationIgnoreCase(String destination);
}
