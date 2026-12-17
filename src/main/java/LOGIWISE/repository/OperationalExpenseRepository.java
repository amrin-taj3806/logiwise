
package LOGIWISE.repository;

import LOGIWISE.entity.OperationalExpense;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OperationalExpenseRepository
        extends JpaRepository<OperationalExpense, Long> {

    List<OperationalExpense> findByExpenseCategoryIgnoreCase(
            String expenseCategory);

    List<OperationalExpense> findByShipmentCodeIgnoreCase(
            String shipmentCode);

    List<OperationalExpense> findByVehicleNumberIgnoreCase(
            String vehicleNumber);
}
