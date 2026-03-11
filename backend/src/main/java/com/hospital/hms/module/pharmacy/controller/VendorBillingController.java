package com.hospital.hms.module.pharmacy.controller;

import com.hospital.hms.module.pharmacy.dto.VendorBillingRequest;
import com.hospital.hms.module.pharmacy.entity.VendorBilling;
import com.hospital.hms.module.pharmacy.service.VendorBillingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/pharmacy/vendor-billing")
@RequiredArgsConstructor
public class VendorBillingController {

    private final VendorBillingService vendorBillingService;

    @PostMapping
    public ResponseEntity<VendorBilling> createVendorBilling(@RequestBody VendorBillingRequest request) {
        return ResponseEntity.ok(vendorBillingService.createVendorBilling(request));
    }

    @GetMapping
    public ResponseEntity<List<VendorBilling>> getAllVendorBillings() {
        return ResponseEntity.ok(vendorBillingService.getAllVendorBillings());
    }

    @GetMapping("/{id}")
    public ResponseEntity<VendorBilling> getVendorBillingById(@PathVariable Long id) {
        return ResponseEntity.ok(vendorBillingService.getVendorBillingById(id));
    }

    @GetMapping("/vendor/{vendorId}")
    public ResponseEntity<List<VendorBilling>> getVendorBillingsByVendor(@PathVariable Long vendorId) {
        return ResponseEntity.ok(vendorBillingService.getVendorBillingsByVendor(vendorId));
    }

    @GetMapping("/pending")
    public ResponseEntity<List<VendorBilling>> getPendingBillings() {
        return ResponseEntity.ok(vendorBillingService.getPendingBillings());
    }

    @PostMapping("/{id}/payment")
    public ResponseEntity<VendorBilling> recordPayment(
            @PathVariable Long id,
            @RequestBody Map<String, Object> paymentData) {
        BigDecimal amount = new BigDecimal(paymentData.get("amount").toString());
        String paymentMode = paymentData.get("paymentMode").toString();
        return ResponseEntity.ok(vendorBillingService.recordPayment(id, amount, paymentMode));
    }
}
