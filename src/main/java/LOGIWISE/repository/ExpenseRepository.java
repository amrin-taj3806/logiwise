
package LOGIWISE.repository;

import LOGIWISE.entity.Expense;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ExpenseRepository extends JpaRepository<Expense, Long> {

    List<Expense> findByShipmentCode(String shipmentCode);

    List<Expense> findByCategoryIgnoreCase(String category);

    List<Expense> findByShipmentCodeIsNull();

}
