package com.hospital.hms.module.pharmacy.controller;

import com.hospital.hms.module.pharmacy.dto.ProfitLossResponse;
import com.hospital.hms.module.pharmacy.service.PharmacyAccountsService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

@RestController
@RequestMapping("/api/pharmacy/accounts")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class PharmacyAccountsController {

    private final PharmacyAccountsService accountsService;

    @GetMapping("/profit-loss")
    public ResponseEntity<ProfitLossResponse> getProfitLossReport(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(accountsService.getProfitLossReport(startDate, endDate));
    }

    @GetMapping("/cash-book")
    public ResponseEntity<Map<String, BigDecimal>> getCashBook(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(accountsService.getCashBook(startDate, endDate));
    }
}
