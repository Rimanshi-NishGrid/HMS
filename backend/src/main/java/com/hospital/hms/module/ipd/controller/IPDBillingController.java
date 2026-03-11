package com.hospital.hms.module.ipd.controller;

import com.hospital.hms.common.dto.ApiResponse;
import com.hospital.hms.module.ipd.dto.IPDBillDto;
import com.hospital.hms.module.ipd.service.IPDBillingService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/ipd/billing")
@RequiredArgsConstructor
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:5174"})
public class IPDBillingController {

    private final IPDBillingService billingService;

    @PostMapping("/generate")
    public ResponseEntity<ApiResponse<IPDBillDto>> generateBill(
            @RequestParam Long admissionId,
            @RequestParam Long userId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate) {
        IPDBillDto bill = billingService.generateBill(admissionId, userId, fromDate, toDate);
        return ResponseEntity.ok(ApiResponse.success("Bill generated successfully", bill));
    }

    @GetMapping("/admission/{admissionId}")
    public ResponseEntity<ApiResponse<List<IPDBillDto>>> getBillsByAdmission(@PathVariable Long admissionId) {
        List<IPDBillDto> bills = billingService.getBillsByAdmission(admissionId);
        return ResponseEntity.ok(ApiResponse.success("Bills retrieved", bills));
    }
}