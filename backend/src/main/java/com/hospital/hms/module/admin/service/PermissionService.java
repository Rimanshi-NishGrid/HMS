package com.hospital.hms.module.admin.service;

import com.hospital.hms.module.admin.dto.PermissionDto;
import com.hospital.hms.module.admin.entity.Department;
import com.hospital.hms.module.admin.entity.Permission;
import com.hospital.hms.module.admin.entity.SuperAdminPermission;
import com.hospital.hms.module.admin.repository.DepartmentRepository;
import com.hospital.hms.module.admin.repository.PermissionRepository;
import com.hospital.hms.module.admin.repository.SuperAdminPermissionRepository;
import com.hospital.hms.module.auth.entity.User;
import com.hospital.hms.module.auth.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class PermissionService {

    private final PermissionRepository permissionRepository;
    private final SuperAdminPermissionRepository superAdminPermissionRepository;
    private final UserRepository userRepository;
    private final DepartmentRepository departmentRepository;

    public List<PermissionDto> getAllPermissions() {
        return permissionRepository.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    public List<PermissionDto> getUserPermissions(Long userId) {
        return superAdminPermissionRepository.findByUser_Id(userId).stream()
                .filter(SuperAdminPermission::getIsActive)
                .map(sp -> PermissionDto.builder()
                        .id(sp.getPermission().getId())
                        .module(sp.getPermission().getModule())
                        .action(sp.getPermission().getAction())
                        .description(sp.getPermission().getDescription())
                        .departmentCode(sp.getDepartment() != null ? sp.getDepartment().getDepartmentCode() : null)
                        .departmentName(sp.getDepartment() != null ? sp.getDepartment().getDepartmentName() : null)
                        .isActive(sp.getIsActive())
                        .build())
                .collect(Collectors.toList());
    }

    @Transactional
    public void assignPermissionsToSuperAdmin(Long superAdminId, List<Long> permissionIds, 
                                             List<Long> departmentIds, Long grantedById) {
        User superAdmin = userRepository.findById(superAdminId)
                .orElseThrow(() -> new RuntimeException("SuperAdmin not found"));
        
        User grantedBy = userRepository.findById(grantedById)
                .orElseThrow(() -> new RuntimeException("Admin not found"));

        // Remove existing permissions
        superAdminPermissionRepository.deleteByUser_Id(superAdminId);

        // Assign new permissions
        for (Long permissionId : permissionIds) {
            Permission permission = permissionRepository.findById(permissionId)
                    .orElseThrow(() -> new RuntimeException("Permission not found: " + permissionId));

            if (departmentIds != null && !departmentIds.isEmpty()) {
                // Assign permission for specific departments
                for (Long deptId : departmentIds) {
                    Department department = departmentRepository.findById(deptId)
                            .orElseThrow(() -> new RuntimeException("Department not found: " + deptId));

                    SuperAdminPermission sp = SuperAdminPermission.builder()
                            .user(superAdmin)
                            .permission(permission)
                            .department(department)
                            .isActive(true)
                            .grantedBy(grantedBy)
                            .grantedAt(LocalDateTime.now())
                            .build();

                    superAdminPermissionRepository.save(sp);
                }
            } else {
                // Assign permission for all departments (null department)
                SuperAdminPermission sp = SuperAdminPermission.builder()
                        .user(superAdmin)
                        .permission(permission)
                        .department(null)
                        .isActive(true)
                        .grantedBy(grantedBy)
                        .grantedAt(LocalDateTime.now())
                        .build();

                superAdminPermissionRepository.save(sp);
            }
        }

        log.info("Assigned {} permissions to SuperAdmin {}", permissionIds.size(), superAdminId);
    }

    public boolean userHasPermission(Long userId, String module, String action) {
        return superAdminPermissionRepository.findByUser_Id(userId).stream()
                .filter(SuperAdminPermission::getIsActive)
                .anyMatch(sp -> sp.getPermission().getModule().equals(module) 
                        && sp.getPermission().getAction().equals(action));
    }

    public boolean userHasDepartmentAccess(Long userId, String departmentCode) {
        return superAdminPermissionRepository.findByUser_Id(userId).stream()
                .filter(SuperAdminPermission::getIsActive)
                .anyMatch(sp -> sp.getDepartment() == null 
                        || sp.getDepartment().getDepartmentCode().equals(departmentCode));
    }

    private PermissionDto mapToDto(Permission permission) {
        return PermissionDto.builder()
                .id(permission.getId())
                .module(permission.getModule())
                .action(permission.getAction())
                .description(permission.getDescription())
                .isActive(permission.getIsActive())
                .build();
    }
}
