package com.hospital.hms.module.pharmacy.controller;

import com.hospital.hms.common.dto.ApiResponse;
import com.hospital.hms.module.pharmacy.dto.PharmacySummaryDto;
import com.hospital.hms.module.pharmacy.service.StockAlertService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/pharmacy")
@RequiredArgsConstructor
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:5174"})
public class PharmacyController {

    private final StockAlertService stockAlertService;

    @GetMapping("/summary")
    public ResponseEntity<ApiResponse<PharmacySummaryDto>> getPharmacySummary(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        PharmacySummaryDto summary = stockAlertService.getPharmacySummary(date);
        return ResponseEntity.ok(ApiResponse.success("Pharmacy summary retrieved", summary));
    }
}