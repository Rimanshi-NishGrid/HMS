package com.hospital.hms.module.pharmacy.controller;

import com.hospital.hms.module.pharmacy.dto.CustomerPaymentRequest;
import com.hospital.hms.module.pharmacy.entity.CustomerPayment;
import com.hospital.hms.module.pharmacy.service.CustomerPaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/pharmacy/customer-payment")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class CustomerPaymentController {

    private final CustomerPaymentService paymentService;

    @PostMapping
    public ResponseEntity<CustomerPayment> createPayment(@RequestBody CustomerPaymentRequest request) {
        CustomerPayment payment = paymentService.createPayment(request);
        return ResponseEntity.ok(payment);
    }

    @GetMapping
    public ResponseEntity<List<CustomerPayment>> getAllPayments() {
        return ResponseEntity.ok(paymentService.getAllPayments());
    }

    @GetMapping("/{id}")
    public ResponseEntity<CustomerPayment> getPaymentById(@PathVariable Long id) {
        return ResponseEntity.ok(paymentService.getPaymentById(id));
    }

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<CustomerPayment>> getPaymentsByCustomer(@PathVariable Long customerId) {
        return ResponseEntity.ok(paymentService.getPaymentsByCustomer(customerId));
    }

    @GetMapping("/customer/{customerId}/total")
    public ResponseEntity<BigDecimal> getTotalPaymentsByCustomer(@PathVariable Long customerId) {
        return ResponseEntity.ok(paymentService.getTotalPaymentsByCustomer(customerId));
    }

    @GetMapping("/sales-invoice/{salesInvoiceId}")
    public ResponseEntity<List<CustomerPayment>> getPaymentsBySalesInvoice(@PathVariable Long salesInvoiceId) {
        return ResponseEntity.ok(paymentService.getPaymentsBySalesInvoice(salesInvoiceId));
    }

    @GetMapping("/date-range")
    public ResponseEntity<List<CustomerPayment>> getPaymentsByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(paymentService.getPaymentsByDateRange(startDate, endDate));
    }
}
