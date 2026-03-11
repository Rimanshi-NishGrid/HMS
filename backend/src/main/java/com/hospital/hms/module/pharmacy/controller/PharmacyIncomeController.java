package com.hospital.hms.module.pharmacy.controller;

import com.hospital.hms.module.pharmacy.dto.IncomeRequest;
import com.hospital.hms.module.pharmacy.entity.PharmacyIncome;
import com.hospital.hms.module.pharmacy.service.PharmacyIncomeService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/pharmacy/income")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class PharmacyIncomeController {

    private final PharmacyIncomeService incomeService;

    @PostMapping
    public ResponseEntity<PharmacyIncome> createIncome(@RequestBody IncomeRequest request) {
        PharmacyIncome income = incomeService.createIncome(request);
        return ResponseEntity.ok(income);
    }

    @GetMapping
    public ResponseEntity<List<PharmacyIncome>> getAllIncome() {
        return ResponseEntity.ok(incomeService.getAllIncome());
    }

    @GetMapping("/{id}")
    public ResponseEntity<PharmacyIncome> getIncomeById(@PathVariable Long id) {
        return ResponseEntity.ok(incomeService.getIncomeById(id));
    }

    @GetMapping("/date-range")
    public ResponseEntity<List<PharmacyIncome>> getIncomeByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(incomeService.getIncomeByDateRange(startDate, endDate));
    }

    @GetMapping("/category/{category}")
    public ResponseEntity<List<PharmacyIncome>> getIncomeByCategory(@PathVariable String category) {
        return ResponseEntity.ok(incomeService.getIncomeByCategory(category));
    }

    @GetMapping("/total/date-range")
    public ResponseEntity<BigDecimal> getTotalIncomeByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(incomeService.getTotalIncomeByDateRange(startDate, endDate));
    }

    @PutMapping("/{id}")
    public ResponseEntity<PharmacyIncome> updateIncome(
            @PathVariable Long id,
            @RequestBody IncomeRequest request) {
        return ResponseEntity.ok(incomeService.updateIncome(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteIncome(@PathVariable Long id) {
        incomeService.deleteIncome(id);
        return ResponseEntity.ok().build();
    }
}
