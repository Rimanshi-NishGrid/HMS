package com.hospital.hms.module.billing.controller;

import com.hospital.hms.common.dto.ApiResponse;
import com.hospital.hms.module.auth.entity.User;
import com.hospital.hms.module.auth.repository.UserRepository;
import com.hospital.hms.module.billing.dto.BillingSummaryDto;
import com.hospital.hms.module.billing.dto.PaymentRequest;
import com.hospital.hms.module.billing.dto.PaymentResponse;
import com.hospital.hms.module.billing.service.PaymentService;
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
@RequestMapping("/api/payments")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:5174"})
public class PaymentController {

    private final PaymentService paymentService;
    private final UserRepository userRepository;

    @PostMapping
    public ResponseEntity<ApiResponse<PaymentResponse>> recordPayment(
            @Valid @RequestBody PaymentRequest request,
            Authentication authentication) {
        try {
            String username = authentication.getName();
            User user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            PaymentResponse response = paymentService.recordPayment(request, user.getId());
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success("Payment recorded successfully", response));
        } catch (RuntimeException e) {
            log.error("Failed to record payment: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }
    @GetMapping
    public ResponseEntity<ApiResponse<List<PaymentResponse>>> getAllPayments(
            @RequestParam Long hospitalId,
            Authentication authentication) {
        try {
            String username = authentication.getName();
            User user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            List<PaymentResponse> payments = paymentService.getAllPaymentsByHospital(hospitalId, user.getId());
            return ResponseEntity.ok(ApiResponse.success("Payments retrieved", payments));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }



    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<PaymentResponse>> getPaymentById(
            @PathVariable Long id,
            Authentication authentication) {
        try {
            String username = authentication.getName();
            User user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            PaymentResponse response = paymentService.getPaymentById(id, user.getId());
            return ResponseEntity.ok(ApiResponse.success("Payment found", response));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/number/{paymentNumber}")
    public ResponseEntity<ApiResponse<PaymentResponse>> getPaymentByNumber(
            @PathVariable String paymentNumber,
            Authentication authentication) {
        try {
            String username = authentication.getName();
            User user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            PaymentResponse response = paymentService.getPaymentByNumber(paymentNumber, user.getId());
            return ResponseEntity.ok(ApiResponse.success("Payment found", response));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/bill/{billId}")
    public ResponseEntity<ApiResponse<List<PaymentResponse>>> getPaymentsByBill(
            @PathVariable Long billId,
            Authentication authentication) {
        try {
            String username = authentication.getName();
            User user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            List<PaymentResponse> payments = paymentService.getPaymentsByBill(billId, user.getId());
            return ResponseEntity.ok(ApiResponse.success("Payments retrieved", payments));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/date-range")
    public ResponseEntity<ApiResponse<List<PaymentResponse>>> getPaymentsByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            Authentication authentication) {
        try {
            String username = authentication.getName();
            User user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            List<PaymentResponse> payments = paymentService.getPaymentsByDateRange(startDate, endDate, user.getId());
            return ResponseEntity.ok(ApiResponse.success("Payments retrieved", payments));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/collection/daily")
    public ResponseEntity<ApiResponse<BillingSummaryDto>> getDailyCollection(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            Authentication authentication) {
        try {
            String username = authentication.getName();
            User user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            BillingSummaryDto collection = paymentService.getDailyCollection(date, user.getId());
            return ResponseEntity.ok(ApiResponse.success("Daily collection retrieved", collection));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/method/{paymentMode}")
    public ResponseEntity<ApiResponse<List<PaymentResponse>>> getPaymentsByMethod(
            @PathVariable String paymentMode,
            @RequestParam Long hospitalId,
            Authentication authentication) {
        try {
            String username = authentication.getName();
            User user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            List<PaymentResponse> payments = paymentService.getPaymentsByMethod(paymentMode, hospitalId, user.getId());
            return ResponseEntity.ok(ApiResponse.success("Payments retrieved", payments));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

}
