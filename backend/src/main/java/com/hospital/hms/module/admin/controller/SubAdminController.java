package com.hospital.hms.module.admin.controller;

import com.hospital.hms.common.dto.ApiResponse;
import com.hospital.hms.module.admin.dto.DepartmentAssignmentDto;
import com.hospital.hms.module.admin.dto.SubAdminRequest;
import com.hospital.hms.module.admin.service.SubAdminService;
import com.hospital.hms.module.auth.dto.UserResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/sub-admins")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:5174"})
public class SubAdminController {

    private final SubAdminService subAdminService;

    @PostMapping
    public ResponseEntity<ApiResponse<UserResponse>> createSubAdmin(
            @RequestParam Long superAdminId,
            @RequestParam Long hospitalId,
            @Valid @RequestBody SubAdminRequest request) {
        try {
            UserResponse response = subAdminService.createSubAdmin(superAdminId, hospitalId, request);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success("Sub Admin created successfully", response));
        } catch (RuntimeException e) {
            log.error("Failed to create Sub Admin: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<UserResponse>>> getAllSubAdmins(
            @RequestParam Long hospitalId) {
        List<UserResponse> subAdmins = subAdminService.getAllSubAdmins(hospitalId);
        return ResponseEntity.ok(ApiResponse.success("Sub Admins retrieved", subAdmins));
    }

    @GetMapping("/{subAdminId}/departments")
    public ResponseEntity<ApiResponse<List<DepartmentAssignmentDto>>> getSubAdminDepartments(
            @PathVariable Long subAdminId) {
        List<DepartmentAssignmentDto> departments = subAdminService.getSubAdminDepartments(subAdminId);
        return ResponseEntity.ok(ApiResponse.success("Departments retrieved", departments));
    }

    @PutMapping("/{subAdminId}/departments")
    public ResponseEntity<ApiResponse<Void>> updateSubAdminDepartments(
            @PathVariable Long subAdminId,
            @RequestParam Long superAdminId,
            @Valid @RequestBody List<DepartmentAssignmentDto> departments) {
        try {
            subAdminService.updateSubAdminDepartments(superAdminId, subAdminId, departments);
            return ResponseEntity.ok(ApiResponse.success("Departments updated successfully", null));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @DeleteMapping("/{subAdminId}")
    public ResponseEntity<ApiResponse<Void>> deleteSubAdmin(
            @PathVariable Long subAdminId,
            @RequestParam Long superAdminId) {
        try {
            subAdminService.deleteSubAdmin(superAdminId, subAdminId);
            return ResponseEntity.ok(ApiResponse.success("Sub Admin deleted successfully", null));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }
}
