package com.hospital.hms.module.lab.controller;

import com.hospital.hms.common.dto.ApiResponse;
import com.hospital.hms.module.auth.entity.User;
import com.hospital.hms.module.auth.repository.UserRepository;
import com.hospital.hms.module.lab.dto.LabOrderRequest;
import com.hospital.hms.module.lab.dto.LabOrderResponse;
import com.hospital.hms.module.lab.dto.LabSummaryDto;
import com.hospital.hms.module.lab.service.LabOrderService;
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
@RequestMapping("/api/lab/orders")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:5174"})
public class LabOrderController {

    private final LabOrderService labOrderService;
    private final UserRepository userRepository;

    @PostMapping
    public ResponseEntity<ApiResponse<LabOrderResponse>> createLabOrder(
            @Valid @RequestBody LabOrderRequest request,
            Authentication authentication) {
        try {
            String username = authentication.getName();
            User user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            LabOrderResponse response = labOrderService.createLabOrder(request, user.getId());
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success("Lab order created successfully", response));
        } catch (RuntimeException e) {
            log.error("Lab order creation failed: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<LabOrderResponse>> getLabOrderById(
            @PathVariable Long id,
            Authentication authentication) {
        try {
            String username = authentication.getName();
            User user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            LabOrderResponse response = labOrderService.getLabOrderById(id, user.getId());
            return ResponseEntity.ok(ApiResponse.success("Lab order found", response));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/number/{orderNumber}")
    public ResponseEntity<ApiResponse<LabOrderResponse>> getLabOrderByNumber(
            @PathVariable String orderNumber,
            Authentication authentication) {
        try {
            String username = authentication.getName();
            User user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            LabOrderResponse response = labOrderService.getLabOrderByNumber(orderNumber, user.getId());
            return ResponseEntity.ok(ApiResponse.success("Lab order found", response));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/patient/{patientId}")
    public ResponseEntity<ApiResponse<List<LabOrderResponse>>> getLabOrdersByPatient(
            @PathVariable Long patientId,
            Authentication authentication) {
        try {
            String username = authentication.getName();
            User user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            List<LabOrderResponse> orders = labOrderService.getLabOrdersByPatient(patientId, user.getId());
            return ResponseEntity.ok(ApiResponse.success("Lab orders retrieved", orders));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<ApiResponse<List<LabOrderResponse>>> getLabOrdersByStatus(
            @PathVariable String status,
            Authentication authentication) {
        try {
            String username = authentication.getName();
            User user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            List<LabOrderResponse> orders = labOrderService.getLabOrdersByStatus(status, user.getId());
            return ResponseEntity.ok(ApiResponse.success("Lab orders retrieved", orders));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/date-range")
    public ResponseEntity<ApiResponse<List<LabOrderResponse>>> getLabOrdersByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            Authentication authentication) {
        try {
            String username = authentication.getName();
            User user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            List<LabOrderResponse> orders = labOrderService.getLabOrdersByDateRange(startDate, endDate, user.getId());
            return ResponseEntity.ok(ApiResponse.success("Lab orders retrieved", orders));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ApiResponse<LabOrderResponse>> updateOrderStatus(
            @PathVariable Long id,
            @RequestParam String status,
            Authentication authentication) {
        try {
            String username = authentication.getName();
            User user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            LabOrderResponse response = labOrderService.updateOrderStatus(id, status, user.getId());
            return ResponseEntity.ok(ApiResponse.success("Order status updated", response));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @PatchMapping("/{id}/collect-sample")
    public ResponseEntity<ApiResponse<LabOrderResponse>> collectSample(
            @PathVariable Long id,
            Authentication authentication) {
        try {
            String username = authentication.getName();
            User user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            LabOrderResponse response = labOrderService.collectSample(id, user.getId());
            return ResponseEntity.ok(ApiResponse.success("Sample collected", response));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/summary/daily")
    public ResponseEntity<ApiResponse<LabSummaryDto>> getDailySummary(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            Authentication authentication) {
        try {
            String username = authentication.getName();
            User user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            LabSummaryDto summary = labOrderService.getLabSummary(date, user.getId());
            return ResponseEntity.ok(ApiResponse.success("Daily summary retrieved", summary));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    // Patient Portal Access
    @GetMapping("/patient/my-orders")
    public ResponseEntity<ApiResponse<List<LabOrderResponse>>> getMyLabOrders(
            Authentication authentication) {
        try {
            String username = authentication.getName();
            User user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            
            // Assuming patient is linked to user - adjust based on your data model
            List<LabOrderResponse> orders = labOrderService.getLabOrdersByPatient(user.getId(), user.getId());
            return ResponseEntity.ok(ApiResponse.success("Lab orders retrieved", orders));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    // Doctor Portal Access
    @GetMapping("/doctor/my-ordered-tests")
    public ResponseEntity<ApiResponse<List<LabOrderResponse>>> getMyOrderedTests(
            Authentication authentication) {
        try {
            String username = authentication.getName();
            User user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            
            List<LabOrderResponse> orders = labOrderService.getLabOrdersByDoctor(user.getId(), user.getId());
            return ResponseEntity.ok(ApiResponse.success("Lab orders retrieved", orders));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }
}