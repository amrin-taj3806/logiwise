
package LOGIWISE.controller;

import LOGIWISE.entity.OperationalExpense;
import LOGIWISE.repository.OperationalExpenseRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/operational-expenses")
@CrossOrigin(origins = "*")
public class OperationalExpenseController {

    private final OperationalExpenseRepository repository;

    public OperationalExpenseController(
            OperationalExpenseRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<OperationalExpense> getAll() {
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<OperationalExpense> getById(
            @PathVariable Long id) {
        return repository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> create(
            @RequestBody OperationalExpense expense) {

        String error = validate(expense);

        if (error != null) {
            return ResponseEntity.badRequest().body(error);
        }

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(repository.save(expense));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(
            @PathVariable Long id,
            @RequestBody OperationalExpense updated) {

        return repository.findById(id)
                .map(existing -> {
                    String error = validate(updated);

                    if (error != null) {
                        return ResponseEntity.badRequest().body((Object) error);
                    }

                    existing.setExpenseCategory(updated.getExpenseCategory());
                    existing.setExpenseName(updated.getExpenseName());
                    existing.setShipmentCode(updated.getShipmentCode());
                    existing.setVehicleNumber(updated.getVehicleNumber());
                    existing.setLocation(updated.getLocation());
                    existing.setAmount(updated.getAmount());
                    existing.setExpenseDate(updated.getExpenseDate());
                    existing.setPaymentMethod(updated.getPaymentMethod());
                    existing.setReferenceNumber(updated.getReferenceNumber());
                    existing.setDescription(updated.getDescription());

                    return ResponseEntity.ok(
                            (Object) repository.save(existing));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {

        if (!repository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        repository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    private String validate(OperationalExpense expense) {

        if (expense.getExpenseCategory() == null
                || expense.getExpenseCategory().isBlank()) {
            return "Expense category is required.";
        }

        if (expense.getExpenseName() == null
                || expense.getExpenseName().isBlank()) {
            return "Expense name is required.";
        }

        if (expense.getAmount() == null
                || expense.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            return "Amount must be greater than zero.";
        }

        if (expense.getExpenseDate() == null) {
            return "Expense date is required.";
        }

        return null;
    }
}
