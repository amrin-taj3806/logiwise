
package LOGIWISE.repository;

import LOGIWISE.entity.Delivery;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DeliveryRepository extends JpaRepository<Delivery, Long> {

    List<Delivery> findByDeliveryStatusIgnoreCase(String deliveryStatus);

    List<Delivery> findByShipmentCodeIgnoreCase(String shipmentCode);

    List<Delivery> findByDriverCodeIgnoreCase(String driverCode);

    List<Delivery> findByVehicleNumberIgnoreCase(String vehicleNumber);

    List<Delivery> findByOriginIgnoreCase(String origin);

    List<Delivery> findByDestinationIgnoreCase(String destination);
}
