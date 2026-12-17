
package LOGIWISE.repository;

import LOGIWISE.entity.Vehicle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VehicleRepository extends JpaRepository<Vehicle, Long> {

    Optional<Vehicle> findByVehicleNumberIgnoreCase(String vehicleNumber);

    List<Vehicle> findByVehicleTypeIgnoreCase(String vehicleType);

    List<Vehicle> findByVehicleStatusIgnoreCase(String vehicleStatus);

    List<Vehicle> findByFuelTypeIgnoreCase(String fuelType);
}
