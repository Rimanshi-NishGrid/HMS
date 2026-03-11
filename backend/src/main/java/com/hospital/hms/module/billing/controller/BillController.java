package com.hospital.hms.module.billing.controller;

import com.hospital.hms.common.dto.ApiResponse;
import com.hospital.hms.module.auth.entity.User;
import com.hospital.hms.module.auth.repository.UserRepository;
import com.hospital.hms.module.billing.dto.BillRequest;
import com.hospital.hms.module.billing.dto.BillResponse;
import com.hospital.hms.module.billing.dto.BillingSummaryDto;
import com.hospital.hms.module.billing.service.BillService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/bills")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:5174"})
public class BillController {

    private final BillService billService;
    private final UserRepository userRepository;

    @PostMapping
    public ResponseEntity<ApiResponse<BillResponse>> createBill(
            @Valid @RequestBody BillRequest request,
            Authentication authentication) {
        try {
            String username = authentication.getName();
            User user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            BillResponse response = billService.createBill(request, user.getId());
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success("Bill created successfully", response));
        } catch (RuntimeException e) {
            log.error("Failed to create bill: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }
    @GetMapping
    public ResponseEntity<ApiResponse<List<BillResponse>>> getAllBills(
            @RequestParam Long hospitalId,
            Authentication authentication) {
        try {
            String username = authentication.getName();
            User user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            List<BillResponse> bills = billService.getAllBillsByHospital(hospitalId, user.getId());
            return ResponseEntity.ok(ApiResponse.success("Bills retrieved", bills));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }



    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<BillResponse>> getBillById(
            @PathVariable Long id,
            Authentication authentication) {
        try {
            String username = authentication.getName();
            User user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            BillResponse response = billService.getBillById(id, user.getId());
            return ResponseEntity.ok(ApiResponse.success("Bill found", response));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/number/{billNumber}")
    public ResponseEntity<ApiResponse<BillResponse>> getBillByNumber(
            @PathVariable String billNumber,
            Authentication authentication) {
        try {
            String username = authentication.getName();
            User user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            BillResponse response = billService.getBillByNumber(billNumber, user.getId());
            return ResponseEntity.ok(ApiResponse.success("Bill found", response));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/patient/{patientId}")
    public ResponseEntity<ApiResponse<List<BillResponse>>> getBillsByPatient(
            @PathVariable Long patientId,
            Authentication authentication) {
        try {
            String username = authentication.getName();
            User user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            List<BillResponse> bills = billService.getBillsByPatient(patientId, user.getId());
            return ResponseEntity.ok(ApiResponse.success("Bills retrieved", bills));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/date/{date}")
    public ResponseEntity<ApiResponse<List<BillResponse>>> getBillsByDate(
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            Authentication authentication) {
        try {
            String username = authentication.getName();
            User user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            List<BillResponse> bills = billService.getBillsByDate(date, user.getId());
            return ResponseEntity.ok(ApiResponse.success("Bills retrieved", bills));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<ApiResponse<List<BillResponse>>> getBillsByStatus(
            @PathVariable String status,
            Authentication authentication) {
        try {
            String username = authentication.getName();
            User user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            List<BillResponse> bills = billService.getBillsByStatus(status, user.getId());
            return ResponseEntity.ok(ApiResponse.success("Bills retrieved", bills));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/revenue/daily")
    public ResponseEntity<ApiResponse<BillingSummaryDto>> getDailyRevenue(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            Authentication authentication) {
        try {
            String username = authentication.getName();
            User user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            BillingSummaryDto revenue = billService.getDailyRevenue(date, user.getId());
            return ResponseEntity.ok(ApiResponse.success("Daily revenue retrieved", revenue));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }
}
