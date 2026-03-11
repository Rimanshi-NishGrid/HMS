package com.hospital.hms.module.pharmacy.controller;

import com.hospital.hms.module.pharmacy.dto.PurchaseReturnRequest;
import com.hospital.hms.module.pharmacy.dto.PurchaseReturnResponse;
import com.hospital.hms.module.pharmacy.entity.PurchaseReturn;
import com.hospital.hms.module.pharmacy.service.PurchaseReturnService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/pharmacy/purchase-returns")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class PurchaseReturnController {

    private final PurchaseReturnService purchaseReturnService;

    @PostMapping
    public ResponseEntity<PurchaseReturnResponse> createPurchaseReturn(@Valid @RequestBody PurchaseReturnRequest request) {
        PurchaseReturn purchaseReturn = purchaseReturnService.createPurchaseReturn(request);
        return ResponseEntity.ok(convertToResponse(purchaseReturn));
    }

    @GetMapping
    public ResponseEntity<List<PurchaseReturnResponse>> getAllPurchaseReturns() {
        List<PurchaseReturn> returns = purchaseReturnService.getAllPurchaseReturns();
        List<PurchaseReturnResponse> responses = returns.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PurchaseReturnResponse> getPurchaseReturnById(@PathVariable Long id) {
        PurchaseReturn purchaseReturn = purchaseReturnService.getPurchaseReturnById(id);
        return ResponseEntity.ok(convertToResponse(purchaseReturn));
    }

    @GetMapping("/vendor/{vendorId}")
    public ResponseEntity<List<PurchaseReturnResponse>> getPurchaseReturnsByVendor(@PathVariable Long vendorId) {
        List<PurchaseReturn> returns = purchaseReturnService.getPurchaseReturnsByVendor(vendorId);
        List<PurchaseReturnResponse> responses = returns.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/date-range")
    public ResponseEntity<List<PurchaseReturnResponse>> getPurchaseReturnsByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        List<PurchaseReturn> returns = purchaseReturnService.getPurchaseReturnsByDateRange(startDate, endDate);
        List<PurchaseReturnResponse> responses = returns.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    private PurchaseReturnResponse convertToResponse(PurchaseReturn purchaseReturn) {
        return PurchaseReturnResponse.builder()
                .id(purchaseReturn.getId())
                .returnNumber(purchaseReturn.getReturnNumber())
                .vendorName(purchaseReturn.getVendor().getVendorName())
                .returnDate(purchaseReturn.getReturnDate())
                .totalReturnAmount(purchaseReturn.getTotalReturnAmount())
                .creditNoteAmount(purchaseReturn.getCreditNoteAmount())
                .returnReason(purchaseReturn.getReturnReason())
                .notes(purchaseReturn.getNotes())
                .status("COMPLETED")
                .build();
    }
}