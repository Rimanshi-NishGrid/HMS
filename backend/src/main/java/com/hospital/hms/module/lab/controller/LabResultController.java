package com.hospital.hms.module.lab.controller;

import com.hospital.hms.common.dto.ApiResponse;
import com.hospital.hms.module.auth.entity.User;
import com.hospital.hms.module.auth.repository.UserRepository;
import com.hospital.hms.module.lab.dto.LabResultRequest;
import com.hospital.hms.module.lab.dto.LabResultResponse;
import com.hospital.hms.module.lab.service.LabResultService;
import com.hospital.hms.module.lab.service.LabPdfService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/lab/results")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:5174"})
public class LabResultController {

    private final LabResultService labResultService;
    private final UserRepository userRepository;
    private final LabPdfService labPdfService;

    @PostMapping
    public ResponseEntity<ApiResponse<LabResultResponse>> createLabResult(
            @Valid @RequestBody LabResultRequest request,
            Authentication authentication) {
        try {
            String username = authentication.getName();
            User user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            LabResultResponse response = labResultService.createLabResult(request, user.getId());
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success("Lab result created successfully", response));
        } catch (RuntimeException e) {
            log.error("Lab result creation failed: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<LabResultResponse>> getLabResultById(
            @PathVariable Long id,
            Authentication authentication) {
        try {
            String username = authentication.getName();
            User user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            LabResultResponse response = labResultService.getLabResultById(id, user.getId());
            return ResponseEntity.ok(ApiResponse.success("Lab result found", response));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/patient/{patientId}")
    public ResponseEntity<ApiResponse<List<LabResultResponse>>> getLabResultsByPatient(
            @PathVariable Long patientId,
            Authentication authentication) {
        try {
            String username = authentication.getName();
            User user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            List<LabResultResponse> results = labResultService.getLabResultsByPatient(patientId, user.getId());
            return ResponseEntity.ok(ApiResponse.success("Lab results retrieved", results));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @PatchMapping("/{id}/verify")
    public ResponseEntity<ApiResponse<LabResultResponse>> verifyResult(
            @PathVariable Long id,
            Authentication authentication) {
        try {
            String username = authentication.getName();
            User user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            LabResultResponse response = labResultService.verifyLabResult(id, user.getId());
            return ResponseEntity.ok(ApiResponse.success("Result verified", response));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @PatchMapping("/{id}/publish")
    public ResponseEntity<ApiResponse<LabResultResponse>> publishResult(
            @PathVariable Long id,
            Authentication authentication) {
        try {
            String username = authentication.getName();
            User user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            LabResultResponse response = labResultService.publishResult(id, user.getId());
            return ResponseEntity.ok(ApiResponse.success("Result published", response));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/order/{orderId}/pdf")
    public ResponseEntity<byte[]> downloadResultPdf(
            @PathVariable Long orderId,
            Authentication authentication) {
        try {
            String username = authentication.getName();
            User user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            
            byte[] pdfBytes = labPdfService.generateLabResultPdf(orderId);
            
            return ResponseEntity.ok()
                    .header("Content-Type", "application/pdf")
                    .header("Content-Disposition", "attachment; filename=lab-report-" + orderId + ".pdf")
                    .body(pdfBytes);
        } catch (RuntimeException e) {
            log.error("PDF generation failed: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}