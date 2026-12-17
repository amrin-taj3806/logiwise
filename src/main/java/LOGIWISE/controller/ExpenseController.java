
package LOGIWISE.controller;

import LOGIWISE.entity.Expense;
import LOGIWISE.repository.ExpenseRepository;
import LOGIWISE.repository.ShipmentRepository;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/expenses")
@CrossOrigin(origins = "*")
public class ExpenseController {

    private final ExpenseRepository expenseRepository;
    private final ShipmentRepository shipmentRepository;

    public ExpenseController(
            ExpenseRepository expenseRepository,
            ShipmentRepository shipmentRepository) {
        this.expenseRepository = expenseRepository;
        this.shipmentRepository = shipmentRepository;
    }

    @GetMapping
    public List<Expense> getAllExpenses() {
        return expenseRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Expense> getExpenseById(@PathVariable Long id) {
        return expenseRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> createExpense(@RequestBody Expense expense) {

        String validationError = validateExpense(expense);

        if (validationError != null) {
            return ResponseEntity.badRequest().body(validationError);
        }

        if (expense.getShipmentCode() != null
                && !expense.getShipmentCode().isBlank()
                && shipmentRepository.findByShipmentCode(
                        expense.getShipmentCode().trim()).isEmpty()) {
            return ResponseEntity.badRequest()
                    .body("Shipment code does not exist.");
        }

        Expense savedExpense = expenseRepository.save(expense);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(savedExpense);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateExpense(
            @PathVariable Long id,
            @RequestBody Expense updatedExpense) {

        return expenseRepository.findById(id)
                .map(existing -> {

                    String validationError = validateExpense(updatedExpense);

                    if (validationError != null) {
                        return ResponseEntity.badRequest()
                                .body((Object) validationError);
                    }

                    if (updatedExpense.getShipmentCode() != null
                            && !updatedExpense.getShipmentCode().isBlank()
                            && shipmentRepository.findByShipmentCode(
                                    updatedExpense.getShipmentCode().trim()).isEmpty()) {
                        return ResponseEntity.badRequest()
                                .body((Object) "Shipment code does not exist.");
                    }

                    existing.setShipmentCode(updatedExpense.getShipmentCode());
                    existing.setCategory(updatedExpense.getCategory());
                    existing.setDescription(updatedExpense.getDescription());
                    existing.setAmount(updatedExpense.getAmount());
                    existing.setExpenseDate(updatedExpense.getExpenseDate());
                    existing.setPaymentMethod(updatedExpense.getPaymentMethod());
                    existing.setReferenceNumber(updatedExpense.getReferenceNumber());

                    return ResponseEntity.ok(
                            (Object) expenseRepository.save(existing));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteExpense(@PathVariable Long id) {

        if (!expenseRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        expenseRepository.deleteById(id);

        return ResponseEntity.noContent().build();
    }

    private String validateExpense(Expense expense) {

        if (expense.getCategory() == null
                || expense.getCategory().isBlank()) {
            return "Expense category is required.";
        }

        if (expense.getDescription() == null
                || expense.getDescription().isBlank()) {
            return "Expense description is required.";
        }

        if (expense.getAmount() == null
                || expense.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            return "Expense amount must be greater than zero.";
        }

        if (expense.getExpenseDate() == null) {
            return "Expense date is required.";
        }

        return null;
    }
}
