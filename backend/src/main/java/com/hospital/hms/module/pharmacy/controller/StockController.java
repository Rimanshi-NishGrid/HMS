package com.hospital.hms.module.pharmacy.controller;

import com.hospital.hms.common.dto.ApiResponse;
import com.hospital.hms.module.pharmacy.dto.MedicineBatchDto;
import com.hospital.hms.module.pharmacy.dto.StockAlertDto;
import com.hospital.hms.module.pharmacy.dto.StockTransactionRequest;
import com.hospital.hms.module.pharmacy.service.StockAlertService;
import com.hospital.hms.module.pharmacy.service.StockService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pharmacy/stock")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:5174"})
public class StockController {

    private final StockService stockService;
    private final StockAlertService stockAlertService;

    @PostMapping("/batches")
    public ResponseEntity<ApiResponse<MedicineBatchDto>> createBatch(
            @RequestParam Long userId,
            @Valid @RequestBody MedicineBatchDto dto) {
        try {
            MedicineBatchDto response = stockService.createBatch(userId, dto);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success("Batch created successfully", response));
        } catch (RuntimeException e) {
            log.error("Batch creation failed: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @PostMapping("/transactions")
    public ResponseEntity<ApiResponse<Void>> recordTransaction(
            @RequestParam Long userId,
            @Valid @RequestBody StockTransactionRequest request) {
        try {
            stockService.recordStockTransaction(userId, request);
            return ResponseEntity.ok(ApiResponse.success("Transaction recorded successfully", null));
        } catch (RuntimeException e) {
            log.error("Transaction recording failed: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/batches/medicine/{medicineId}")
    public ResponseEntity<ApiResponse<List<MedicineBatchDto>>> getBatchesByMedicine(
            @PathVariable Long medicineId) {
        List<MedicineBatchDto> batches = stockService.getBatchesByMedicine(medicineId);
        return ResponseEntity.ok(ApiResponse.success("Batches retrieved", batches));
    }

    @GetMapping("/alerts/low-stock")
    public ResponseEntity<ApiResponse<List<StockAlertDto>>> getLowStockAlerts() {
        List<StockAlertDto> alerts = stockAlertService.getLowStockAlerts();
        return ResponseEntity.ok(ApiResponse.success("Low stock alerts", alerts));
    }

    @GetMapping("/alerts/expiry")
    public ResponseEntity<ApiResponse<List<StockAlertDto>>> getExpiryAlerts(
            @RequestParam(defaultValue = "90") Integer daysAhead) {
        List<StockAlertDto> alerts = stockAlertService.getExpiryAlerts(daysAhead);
        return ResponseEntity.ok(ApiResponse.success("Expiry alerts", alerts));
    }

    @GetMapping("/alerts/all")
    public ResponseEntity<ApiResponse<List<StockAlertDto>>> getAllAlerts() {
        List<StockAlertDto> alerts = stockAlertService.getAllAlerts();
        return ResponseEntity.ok(ApiResponse.success("All alerts", alerts));
    }

    @GetMapping("/batches/expiring")
    public ResponseEntity<ApiResponse<List<MedicineBatchDto>>> getExpiringBatches(
            @RequestParam(defaultValue = "90") Integer daysAhead) {
        List<MedicineBatchDto> batches = stockService.getExpiringBatches(daysAhead);
        return ResponseEntity.ok(ApiResponse.success("Expiring batches", batches));
    }

    @PostMapping("/batches/mark-expired")
    public ResponseEntity<ApiResponse<Void>> markExpiredBatches() {
        stockService.markExpiredBatches();
        return ResponseEntity.ok(ApiResponse.success("Expired batches marked", null));
    }
}