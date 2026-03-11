package com.hospital.hms.module.pharmacy.controller;

import com.hospital.hms.common.dto.ApiResponse;
import com.hospital.hms.module.pharmacy.dto.CustomerReturnRequest;
import com.hospital.hms.module.pharmacy.dto.CustomerReturnResponse;
import com.hospital.hms.module.pharmacy.service.CustomerReturnService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/pharmacy/customer-returns")
@RequiredArgsConstructor
public class CustomerReturnController {

    private final CustomerReturnService customerReturnService;

    @PostMapping
    public ResponseEntity<ApiResponse<CustomerReturnResponse>> createCustomerReturn(
            @Valid @RequestBody CustomerReturnRequest request) {
        CustomerReturnResponse response = customerReturnService.createCustomerReturn(request);
        return ResponseEntity.ok(ApiResponse.success("Customer return created successfully", response));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Page<CustomerReturnResponse>>> getAllCustomerReturns(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<CustomerReturnResponse> returns = customerReturnService.getAllCustomerReturns(pageable);
        return ResponseEntity.ok(ApiResponse.success("Customer returns retrieved successfully", returns));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CustomerReturnResponse>> getCustomerReturnById(@PathVariable Long id) {
        CustomerReturnResponse response = customerReturnService.getCustomerReturnById(id);
        return ResponseEntity.ok(ApiResponse.success("Customer return retrieved successfully", response));
    }

    @GetMapping("/number/{returnNumber}")
    public ResponseEntity<ApiResponse<CustomerReturnResponse>> getCustomerReturnByNumber(@PathVariable String returnNumber) {
        CustomerReturnResponse response = customerReturnService.getCustomerReturnByNumber(returnNumber);
        return ResponseEntity.ok(ApiResponse.success("Customer return retrieved successfully", response));
    }

    @GetMapping("/date-range")
    public ResponseEntity<ApiResponse<List<CustomerReturnResponse>>> getCustomerReturnsByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        List<CustomerReturnResponse> returns = customerReturnService.getCustomerReturnsByDateRange(startDate, endDate);
        return ResponseEntity.ok(ApiResponse.success("Customer returns retrieved successfully", returns));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<Page<CustomerReturnResponse>>> searchCustomerReturnsByCustomerName(
            @RequestParam String customerName,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<CustomerReturnResponse> returns = customerReturnService.searchCustomerReturnsByCustomerName(customerName, pageable);
        return ResponseEntity.ok(ApiResponse.success("Customer returns retrieved successfully", returns));
    }
}