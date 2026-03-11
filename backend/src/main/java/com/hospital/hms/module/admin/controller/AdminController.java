package com.hospital.hms.module.admin.controller;

import com.hospital.hms.common.dto.ApiResponse;
import com.hospital.hms.module.admin.dto.CreateSuperAdminRequest;
import com.hospital.hms.module.admin.dto.PermissionDto;
import com.hospital.hms.module.admin.service.AdminService;
import com.hospital.hms.module.admin.service.PermissionService;
import com.hospital.hms.module.auth.dto.UserResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:5174"})
public class AdminController {

    private final AdminService adminService;
    private final PermissionService permissionService;

    @PostMapping("/create-superadmin")
    public ResponseEntity<ApiResponse<UserResponse>> createSuperAdmin(
            @RequestParam Long adminId,
            @RequestParam Long hospitalId,
            @Valid @RequestBody CreateSuperAdminRequest request) {
        try {
            UserResponse response = adminService.createSuperAdmin(adminId, hospitalId, request);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success("SuperAdmin created successfully", response));
        } catch (RuntimeException e) {
            log.error("Failed to create SuperAdmin: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/superadmins")
    public ResponseEntity<ApiResponse<List<UserResponse>>> getAllSuperAdmins(
            @RequestParam Long hospitalId) {
        List<UserResponse> superAdmins = adminService.getAllSuperAdmins(hospitalId);
        return ResponseEntity.ok(ApiResponse.success("SuperAdmins retrieved", superAdmins));
    }

    @GetMapping("/all-users")
    public ResponseEntity<ApiResponse<List<UserResponse>>> getAllUsers(
            @RequestParam Long hospitalId) {
        List<UserResponse> users = adminService.getAllUsers(hospitalId);
        return ResponseEntity.ok(ApiResponse.success("Users retrieved", users));
    }

    @PostMapping("/toggle-access/{userId}")
    public ResponseEntity<ApiResponse<Void>> toggleUserAccess(
            @PathVariable Long userId,
            @RequestParam Long adminId,
            @RequestParam boolean enable) {
        try {
            adminService.toggleUserAccess(adminId, userId, enable);
            return ResponseEntity.ok(ApiResponse.success(
                    "User access " + (enable ? "enabled" : "disabled"), null));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @PostMapping("/superadmin/{superAdminId}/toggle-feature")
    public ResponseEntity<ApiResponse<Void>> toggleFeature(
            @PathVariable Long superAdminId,
            @RequestParam Long adminId,
            @RequestParam String featureName,
            @RequestParam boolean enable) {
        try {
            adminService.toggleFeature(adminId, superAdminId, featureName, enable);
            return ResponseEntity.ok(ApiResponse.success(
                    "Feature " + (enable ? "enabled" : "disabled"), null));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/superadmin/{superAdminId}/features")
    public ResponseEntity<ApiResponse<List<String>>> getSuperAdminFeatures(
            @PathVariable Long superAdminId) {
        List<String> features = adminService.getSuperAdminFeatures(superAdminId);
        return ResponseEntity.ok(ApiResponse.success("Features retrieved", features));
    }

    @GetMapping("/permissions")
    public ResponseEntity<ApiResponse<List<PermissionDto>>> getAllPermissions() {
        List<PermissionDto> permissions = permissionService.getAllPermissions();
        return ResponseEntity.ok(ApiResponse.success("Permissions retrieved", permissions));
    }

    @GetMapping("/superadmin/{superAdminId}/permissions")
    public ResponseEntity<ApiResponse<List<PermissionDto>>> getSuperAdminPermissions(
            @PathVariable Long superAdminId) {
        List<PermissionDto> permissions = permissionService.getUserPermissions(superAdminId);
        return ResponseEntity.ok(ApiResponse.success("Permissions retrieved", permissions));
    }

    @PutMapping("/superadmin/{superAdminId}/permissions")
    public ResponseEntity<ApiResponse<Void>> updateSuperAdminPermissions(
            @PathVariable Long superAdminId,
            @RequestParam Long adminId,
            @RequestParam List<Long> permissionIds,
            @RequestParam(required = false) List<Long> departmentIds) {
        try {
            permissionService.assignPermissionsToSuperAdmin(
                    superAdminId, permissionIds, departmentIds, adminId);
            return ResponseEntity.ok(ApiResponse.success("Permissions updated successfully", null));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }
}
