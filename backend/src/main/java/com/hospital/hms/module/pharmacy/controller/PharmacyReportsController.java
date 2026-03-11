package com.hospital.hms.module.pharmacy.controller;

import com.hospital.hms.module.pharmacy.dto.*;
import com.hospital.hms.module.pharmacy.service.PharmacyReportsService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/pharmacy/reports")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class PharmacyReportsController {

    private final PharmacyReportsService reportsService;

    @GetMapping("/sales")
    public ResponseEntity<SalesReportResponse> getSalesReport(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(reportsService.getSalesReport(startDate, endDate));
    }

    @GetMapping("/stock")
    public ResponseEntity<StockReportResponse> getStockReport() {
        return ResponseEntity.ok(reportsService.getStockReport());
    }

    @GetMapping("/expiry")
    public ResponseEntity<ExpiryReportResponse> getExpiryReport() {
        return ResponseEntity.ok(reportsService.getExpiryReport());
    }
}
