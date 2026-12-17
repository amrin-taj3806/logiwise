
package LOGIWISE.repository;

import LOGIWISE.entity.FuelRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FuelRecordRepository extends JpaRepository<FuelRecord, Long> {

    List<FuelRecord> findByShipmentCodeIgnoreCase(String shipmentCode);

    List<FuelRecord> findByVehicleNumberIgnoreCase(String vehicleNumber);

    List<FuelRecord> findByFuelTypeIgnoreCase(String fuelType);
}
