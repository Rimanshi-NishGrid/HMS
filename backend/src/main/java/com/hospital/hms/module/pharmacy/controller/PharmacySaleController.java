package com.hospital.hms.module.pharmacy.controller;

import com.hospital.hms.module.pharmacy.dto.PharmacySaleRequest;
import com.hospital.hms.module.pharmacy.entity.PharmacySale;
import com.hospital.hms.module.pharmacy.service.PharmacySaleService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/pharmacy/sales")
@RequiredArgsConstructor
public class PharmacySaleController {

    private final PharmacySaleService pharmacySaleService;

    @PostMapping
    public ResponseEntity<PharmacySale> createSale(@RequestBody PharmacySaleRequest request) {
        return ResponseEntity.ok(pharmacySaleService.createSale(request));
    }

    @GetMapping
    public ResponseEntity<List<PharmacySale>> getAllSales() {
        return ResponseEntity.ok(pharmacySaleService.getAllSales());
    }

    @GetMapping("/{id}")
    public ResponseEntity<PharmacySale> getSaleById(@PathVariable Long id) {
        return ResponseEntity.ok(pharmacySaleService.getSaleById(id));
    }

    @GetMapping("/category/{category}")
    public ResponseEntity<List<PharmacySale>> getSalesByCategory(@PathVariable String category) {
        return ResponseEntity.ok(pharmacySaleService.getSalesByPatientCategory(category));
    }

    @GetMapping("/date-range")
    public ResponseEntity<List<PharmacySale>> getSalesByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        return ResponseEntity.ok(pharmacySaleService.getSalesByDateRange(startDate, endDate));
    }
}
