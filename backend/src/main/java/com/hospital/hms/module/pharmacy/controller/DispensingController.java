package com.hospital.hms.module.pharmacy.controller;

import com.hospital.hms.common.dto.ApiResponse;
import com.hospital.hms.module.pharmacy.dto.DispensingRequest;
import com.hospital.hms.module.pharmacy.dto.DispensingResponse;
import com.hospital.hms.module.pharmacy.service.DispensingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/pharmacy/dispensing")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:5174"})
public class DispensingController {

    private final DispensingService dispensingService;

    @PostMapping
    public ResponseEntity<ApiResponse<DispensingResponse>> createDispensing(
            @RequestParam Long userId,
            @Valid @RequestBody DispensingRequest request) {
        try {
            DispensingResponse response = dispensingService.createDispensing(userId, request);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success("Dispensing record created successfully", response));
        } catch (RuntimeException e) {
            log.error("Dispensing creation failed: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<DispensingResponse>> getDispensingById(@PathVariable Long id) {
        try {
            DispensingResponse response = dispensingService.getDispensingById(id);
            return ResponseEntity.ok(ApiResponse.success("Dispensing record found", response));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/number/{dispensingNumber}")
    public ResponseEntity<ApiResponse<DispensingResponse>> getDispensingByNumber(
            @PathVariable String dispensingNumber) {
        try {
            DispensingResponse response = dispensingService.getDispensingByNumber(dispensingNumber);
            return ResponseEntity.ok(ApiResponse.success("Dispensing record found", response));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/patient/{patientId}")
    public ResponseEntity<ApiResponse<List<DispensingResponse>>> getDispensingsByPatient(
            @PathVariable Long patientId) {
        List<DispensingResponse> dispensings = dispensingService.getDispensingsByPatient(patientId);
        return ResponseEntity.ok(ApiResponse.success("Dispensing records retrieved", dispensings));
    }

    @GetMapping("/date-range")
    public ResponseEntity<ApiResponse<List<DispensingResponse>>> getDispensingsByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        List<DispensingResponse> dispensings = dispensingService.getDispensingsByDateRange(startDate, endDate);
        return ResponseEntity.ok(ApiResponse.success("Dispensing records retrieved", dispensings));
    }

    @GetMapping("/revenue/daily")
    public ResponseEntity<ApiResponse<BigDecimal>> getDailyRevenue(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        BigDecimal revenue = dispensingService.getDailyRevenue(date);
        return ResponseEntity.ok(ApiResponse.success("Daily revenue", revenue));
    }
}