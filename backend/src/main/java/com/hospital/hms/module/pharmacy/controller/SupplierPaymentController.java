package com.hospital.hms.module.pharmacy.controller;

import com.hospital.hms.module.pharmacy.dto.SupplierPaymentRequest;
import com.hospital.hms.module.pharmacy.entity.SupplierPayment;
import com.hospital.hms.module.pharmacy.service.SupplierPaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/pharmacy/supplier-payment")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class SupplierPaymentController {

    private final SupplierPaymentService supplierPaymentService;

    @PostMapping
    public ResponseEntity<SupplierPayment> createPayment(@RequestBody SupplierPaymentRequest request) {
        SupplierPayment payment = supplierPaymentService.createPayment(request);
        return ResponseEntity.ok(payment);
    }

    @GetMapping
    public ResponseEntity<List<SupplierPayment>> getAllPayments() {
        return ResponseEntity.ok(supplierPaymentService.getAllPayments());
    }

    @GetMapping("/{id}")
    public ResponseEntity<SupplierPayment> getPaymentById(@PathVariable Long id) {
        return ResponseEntity.ok(supplierPaymentService.getPaymentById(id));
    }

    @GetMapping("/vendor/{vendorId}")
    public ResponseEntity<List<SupplierPayment>> getPaymentsByVendor(@PathVariable Long vendorId) {
        return ResponseEntity.ok(supplierPaymentService.getPaymentsByVendor(vendorId));
    }

    @GetMapping("/vendor/{vendorId}/total")
    public ResponseEntity<BigDecimal> getTotalPaymentsByVendor(@PathVariable Long vendorId) {
        return ResponseEntity.ok(supplierPaymentService.getTotalPaymentsByVendor(vendorId));
    }

    @GetMapping("/purchase-invoice/{purchaseInvoiceId}")
    public ResponseEntity<List<SupplierPayment>> getPaymentsByPurchaseInvoice(@PathVariable Long purchaseInvoiceId) {
        return ResponseEntity.ok(supplierPaymentService.getPaymentsByPurchaseInvoice(purchaseInvoiceId));
    }

    @GetMapping("/date-range")
    public ResponseEntity<List<SupplierPayment>> getPaymentsByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(supplierPaymentService.getPaymentsByDateRange(startDate, endDate));
    }
}
