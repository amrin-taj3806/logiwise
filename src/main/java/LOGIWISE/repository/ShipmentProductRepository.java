
package LOGIWISE.repository;

import LOGIWISE.entity.ShipmentProduct;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ShipmentProductRepository
        extends JpaRepository<ShipmentProduct, Long> {

    List<ShipmentProduct> findByShipmentId(Long shipmentId);

    List<ShipmentProduct> findByShipmentShipmentCode(String shipmentCode);
}
