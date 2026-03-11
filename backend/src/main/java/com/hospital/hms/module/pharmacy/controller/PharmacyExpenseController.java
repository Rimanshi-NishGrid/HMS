package com.hospital.hms.module.pharmacy.controller;

import com.hospital.hms.module.pharmacy.dto.ExpenseRequest;
import com.hospital.hms.module.pharmacy.entity.PharmacyExpense;
import com.hospital.hms.module.pharmacy.service.PharmacyExpenseService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/pharmacy/expense")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class PharmacyExpenseController {

    private final PharmacyExpenseService expenseService;

    @PostMapping
    public ResponseEntity<PharmacyExpense> createExpense(@RequestBody ExpenseRequest request) {
        PharmacyExpense expense = expenseService.createExpense(request);
        return ResponseEntity.ok(expense);
    }

    @GetMapping
    public ResponseEntity<List<PharmacyExpense>> getAllExpenses() {
        return ResponseEntity.ok(expenseService.getAllExpenses());
    }

    @GetMapping("/{id}")
    public ResponseEntity<PharmacyExpense> getExpenseById(@PathVariable Long id) {
        return ResponseEntity.ok(expenseService.getExpenseById(id));
    }

    @GetMapping("/date-range")
    public ResponseEntity<List<PharmacyExpense>> getExpensesByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(expenseService.getExpensesByDateRange(startDate, endDate));
    }

    @GetMapping("/category/{category}")
    public ResponseEntity<List<PharmacyExpense>> getExpensesByCategory(@PathVariable String category) {
        return ResponseEntity.ok(expenseService.getExpensesByCategory(category));
    }

    @GetMapping("/total/date-range")
    public ResponseEntity<BigDecimal> getTotalExpenseByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(expenseService.getTotalExpenseByDateRange(startDate, endDate));
    }

    @PutMapping("/{id}")
    public ResponseEntity<PharmacyExpense> updateExpense(
            @PathVariable Long id,
            @RequestBody ExpenseRequest request) {
        return ResponseEntity.ok(expenseService.updateExpense(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteExpense(@PathVariable Long id) {
        expenseService.deleteExpense(id);
        return ResponseEntity.ok().build();
    }
}
