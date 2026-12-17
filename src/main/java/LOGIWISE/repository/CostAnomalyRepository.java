
package LOGIWISE.repository;

import LOGIWISE.entity.CostAnomaly;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CostAnomalyRepository
        extends JpaRepository<CostAnomaly, Long> {

    List<CostAnomaly> findBySeverityIgnoreCase(String severity);

    List<CostAnomaly> findByAnomalyTypeIgnoreCase(String anomalyType);

    List<CostAnomaly> findByShipmentCodeIgnoreCase(String shipmentCode);
}
