package com.hospital.hms.module.pharmacy.controller;

import com.hospital.hms.module.pharmacy.dto.SalesInvoiceRequest;
import com.hospital.hms.module.pharmacy.dto.SalesInvoiceResponse;
import com.hospital.hms.module.pharmacy.service.SalesInvoiceService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/pharmacy/sales")
@RequiredArgsConstructor
public class SalesInvoiceController {

    private final SalesInvoiceService salesInvoiceService;

    @PostMapping("/invoice")
    public ResponseEntity<SalesInvoiceResponse> createSalesInvoice(@RequestBody SalesInvoiceRequest request) {
        return ResponseEntity.ok(salesInvoiceService.createSalesInvoice(request));
    }

    @GetMapping("/invoice")
    public ResponseEntity<List<SalesInvoiceResponse>> getAllSalesInvoices() {
        return ResponseEntity.ok(salesInvoiceService.getAllSalesInvoices());
    }

    @GetMapping("/invoice/{id}")
    public ResponseEntity<SalesInvoiceResponse> getSalesInvoiceById(@PathVariable Long id) {
        return ResponseEntity.ok(salesInvoiceService.getSalesInvoiceById(id));
    }

    @GetMapping("/invoice/number/{billNumber}")
    public ResponseEntity<SalesInvoiceResponse> getSalesInvoiceByBillNumber(@PathVariable String billNumber) {
        return ResponseEntity.ok(salesInvoiceService.getSalesInvoiceByBillNumber(billNumber));
    }

    @GetMapping("/today")
    public ResponseEntity<List<SalesInvoiceResponse>> getTodaySales() {
        return ResponseEntity.ok(salesInvoiceService.getTodaySales());
    }

    @GetMapping("/invoices/date-range")
    public ResponseEntity<List<SalesInvoiceResponse>> getSalesByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        return ResponseEntity.ok(salesInvoiceService.getSalesByDateRange(startDate, endDate));
    }
}
