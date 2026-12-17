
package LOGIWISE.repository;

import LOGIWISE.entity.Driver;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DriverRepository extends JpaRepository<Driver, Long> {

    Optional<Driver> findByDriverCodeIgnoreCase(String driverCode);

    List<Driver> findByDriverNameContainingIgnoreCase(String driverName);

    List<Driver> findByDriverStatusIgnoreCase(String driverStatus);

    List<Driver> findByLicenseTypeIgnoreCase(String licenseType);
}
