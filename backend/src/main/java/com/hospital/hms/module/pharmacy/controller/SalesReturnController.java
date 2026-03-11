package com.hospital.hms.module.pharmacy.controller;

import com.hospital.hms.module.pharmacy.dto.SalesReturnRequest;
import com.hospital.hms.module.pharmacy.dto.SalesReturnResponse;
import com.hospital.hms.module.pharmacy.entity.SalesReturn;
import com.hospital.hms.module.pharmacy.service.SalesReturnService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/pharmacy/sales-returns")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class SalesReturnController {

    private final SalesReturnService salesReturnService;

    @PostMapping
    public ResponseEntity<SalesReturnResponse> createSalesReturn(@Valid @RequestBody SalesReturnRequest request) {
        SalesReturn salesReturn = salesReturnService.createSalesReturn(request);
        return ResponseEntity.ok(convertToResponse(salesReturn));
    }

    @GetMapping
    public ResponseEntity<List<SalesReturnResponse>> getAllSalesReturns() {
        List<SalesReturn> returns = salesReturnService.getAllSalesReturns();
        List<SalesReturnResponse> responses = returns.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/{id}")
    public ResponseEntity<SalesReturnResponse> getSalesReturnById(@PathVariable Long id) {
        SalesReturn salesReturn = salesReturnService.getSalesReturnById(id);
        return ResponseEntity.ok(convertToResponse(salesReturn));
    }

    @GetMapping("/dispensing/{dispensingId}")
    public ResponseEntity<List<SalesReturnResponse>> getSalesReturnsByDispensing(@PathVariable Long dispensingId) {
        List<SalesReturn> returns = salesReturnService.getSalesReturnsByDispensing(dispensingId);
        List<SalesReturnResponse> responses = returns.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<SalesReturnResponse>> getSalesReturnsByCustomer(@PathVariable Long customerId) {
        List<SalesReturn> returns = salesReturnService.getSalesReturnsByCustomer(customerId);
        List<SalesReturnResponse> responses = returns.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/date-range")
    public ResponseEntity<List<SalesReturnResponse>> getSalesReturnsByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        List<SalesReturn> returns = salesReturnService.getSalesReturnsByDateRange(startDate, endDate);
        List<SalesReturnResponse> responses = returns.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    private SalesReturnResponse convertToResponse(SalesReturn salesReturn) {
        return SalesReturnResponse.builder()
                .id(salesReturn.getId())
                .returnNumber(salesReturn.getReturnNumber())
                .customerName(salesReturn.getCustomerName())
                .returnDate(salesReturn.getReturnDate())
                .totalReturnAmount(salesReturn.getTotalReturnAmount())
                .refundAmount(salesReturn.getRefundAmount())
                .refundMode(salesReturn.getRefundMode())
                .returnReason(salesReturn.getReturnReason())
                .notes(salesReturn.getNotes())
                .status("COMPLETED")
                .build();
    }
}