package com.hospital.hms.module.admin.controller;

import com.hospital.hms.common.dto.ApiResponse;
import com.hospital.hms.module.admin.dto.DeletionRequestDto;
import com.hospital.hms.module.admin.dto.DeletionRequestResponse;
import com.hospital.hms.module.admin.service.DeletionRequestService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/deletion-requests")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:5174"})
public class DeletionRequestController {

    private final DeletionRequestService deletionRequestService;

    @PostMapping
    public ResponseEntity<ApiResponse<DeletionRequestResponse>> createRequest(
            @RequestParam Long userId,
            @Valid @RequestBody DeletionRequestDto dto) {
        try {
            DeletionRequestResponse response = deletionRequestService.createRequest(userId, dto);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success("Deletion request submitted successfully", response));
        } catch (RuntimeException e) {
            log.error("Failed to create deletion request: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/pending")
    public ResponseEntity<ApiResponse<List<DeletionRequestResponse>>> getPendingRequests() {
        List<DeletionRequestResponse> requests = deletionRequestService.getAllPendingRequests();
        return ResponseEntity.ok(ApiResponse.success("Pending requests retrieved", requests));
    }

    @GetMapping("/my-requests")
    public ResponseEntity<ApiResponse<List<DeletionRequestResponse>>> getMyRequests(
            @RequestParam Long userId) {
        List<DeletionRequestResponse> requests = deletionRequestService.getMyRequests(userId);
        return ResponseEntity.ok(ApiResponse.success("Your requests retrieved", requests));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<DeletionRequestResponse>> getRequestById(
            @PathVariable Long id) {
        try {
            DeletionRequestResponse response = deletionRequestService.getRequestById(id);
            return ResponseEntity.ok(ApiResponse.success("Request found", response));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @PatchMapping("/{id}/approve")
    public ResponseEntity<ApiResponse<DeletionRequestResponse>> approveRequest(
            @PathVariable Long id,
            @RequestParam Long superAdminId,
            @RequestParam(required = false) String comments) {
        try {
            DeletionRequestResponse response = deletionRequestService.approveRequest(
                    id, superAdminId, comments);
            return ResponseEntity.ok(ApiResponse.success("Request approved", response));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @PatchMapping("/{id}/reject")
    public ResponseEntity<ApiResponse<DeletionRequestResponse>> rejectRequest(
            @PathVariable Long id,
            @RequestParam Long superAdminId,
            @RequestParam String reason) {
        try {
            DeletionRequestResponse response = deletionRequestService.rejectRequest(
                    id, superAdminId, reason);
            return ResponseEntity.ok(ApiResponse.success("Request rejected", response));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/pending-count")
    public ResponseEntity<ApiResponse<Long>> getPendingCount() {
        Long count = deletionRequestService.getPendingCount();
        return ResponseEntity.ok(ApiResponse.success("Pending count", count));
    }
}
