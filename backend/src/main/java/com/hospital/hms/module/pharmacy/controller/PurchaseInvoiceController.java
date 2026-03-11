package com.hospital.hms.module.pharmacy.controller;

import com.hospital.hms.module.pharmacy.dto.PurchaseInvoiceRequest;
import com.hospital.hms.module.pharmacy.entity.PurchaseInvoice;
import com.hospital.hms.module.pharmacy.service.PurchaseInvoiceService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/pharmacy/purchase")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class PurchaseInvoiceController {

    private final PurchaseInvoiceService purchaseInvoiceService;

    @PostMapping("/invoice")
    public ResponseEntity<PurchaseInvoice> createPurchase(@RequestBody PurchaseInvoiceRequest request) {
        PurchaseInvoice invoice = purchaseInvoiceService.createPurchase(request);
        return ResponseEntity.ok(invoice);
    }

    @GetMapping("/invoice")
    public ResponseEntity<List<PurchaseInvoice>> getAllPurchases() {
        return ResponseEntity.ok(purchaseInvoiceService.getAllPurchases());
    }

    @GetMapping("/invoice/{id}")
    public ResponseEntity<PurchaseInvoice> getPurchaseById(@PathVariable Long id) {
        return ResponseEntity.ok(purchaseInvoiceService.getPurchaseById(id));
    }

    @GetMapping("/vendor/{vendorId}")
    public ResponseEntity<List<PurchaseInvoice>> getPurchasesByVendor(@PathVariable Long vendorId) {
        return ResponseEntity.ok(purchaseInvoiceService.getPurchasesByVendor(vendorId));
    }

    @GetMapping("/date-range")
    public ResponseEntity<List<PurchaseInvoice>> getPurchasesByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(purchaseInvoiceService.getPurchasesByDateRange(startDate, endDate));
    }

    @GetMapping("/payment-status/{status}")
    public ResponseEntity<List<PurchaseInvoice>> getPurchasesByPaymentStatus(@PathVariable String status) {
        return ResponseEntity.ok(purchaseInvoiceService.getPurchasesByPaymentStatus(status));
    }
}
