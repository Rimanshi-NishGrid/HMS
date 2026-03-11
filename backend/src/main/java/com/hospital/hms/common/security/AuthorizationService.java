package com.hospital.hms.common.security;

import com.hospital.hms.module.admin.entity.Department;
import com.hospital.hms.module.admin.entity.UserDepartment;
import com.hospital.hms.module.admin.repository.DepartmentRepository;
import com.hospital.hms.module.admin.repository.UserDepartmentRepository;
import com.hospital.hms.module.auth.entity.User;
import com.hospital.hms.module.auth.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthorizationService {

    private final UserRepository userRepository;
    private final UserDepartmentRepository userDepartmentRepository;
    private final DepartmentRepository departmentRepository;

    /**
     * Check if user is Super Admin
     */
    public boolean isSuperAdmin(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return user.getRoles().stream()
                .anyMatch(role -> role.getRoleName().equals("SUPER_ADMIN"));
    }

    /**
     * Check if user is Sub Admin
     */
    public boolean isSubAdmin(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return user.getRoles().stream()
                .anyMatch(role -> role.getRoleName().equals("SUB_ADMIN"));
    }

    /**
     * Check if user can delete in a specific department
     */
    public boolean canDelete(Long userId, String departmentCode) {
        if (isSuperAdmin(userId)) {
            return true;
        }

        return userDepartmentRepository.hasDeletePermission(userId, departmentCode);
    }

    /**
     * Check if user can create in a specific department
     */
    public boolean canCreate(Long userId, String departmentCode) {
        if (isSuperAdmin(userId)) {
            return true;
        }

        List<UserDepartment> userDepts = userDepartmentRepository.findByUser_Id(userId);

        return userDepts.stream()
                .anyMatch(ud ->
                        ud.getDepartment().getDepartmentCode().equals(departmentCode)
                                && Boolean.TRUE.equals(ud.getCanCreate()));
    }

    /**
     * Check if user can update in a specific department
     */
    public boolean canUpdate(Long userId, String departmentCode) {
        if (isSuperAdmin(userId)) {
            return true;
        }

        List<UserDepartment> userDepts = userDepartmentRepository.findByUser_Id(userId);

        return userDepts.stream()
                .anyMatch(ud ->
                        ud.getDepartment().getDepartmentCode().equals(departmentCode)
                                && Boolean.TRUE.equals(ud.getCanUpdate()));
    }

    /**
     * Check if user can read/view in a specific department
     */
    public boolean canRead(Long userId, String departmentCode) {
        if (isSuperAdmin(userId)) {
            return true;
        }

        List<UserDepartment> userDepts = userDepartmentRepository.findByUser_Id(userId);

        return userDepts.stream()
                .anyMatch(ud -> ud.getDepartment().getDepartmentCode().equals(departmentCode));
    }

    /**
     * Get all departments assigned to a user
     */
    public List<String> getUserDepartments(Long userId) {
        if (isSuperAdmin(userId)) {
            return List.of("ALL");
        }

        return userDepartmentRepository.findByUser_Id(userId).stream()
                .map(ud -> ud.getDepartment().getDepartmentCode())
                .collect(Collectors.toList());
    }

    /**
     * Get user department permissions
     */
    public List<UserDepartment> getUserDepartmentPermissions(Long userId) {
        return userDepartmentRepository.findByUser_Id(userId);
    }

    /**
     * Validate user has permission for an action in a department
     * Throws exception if not authorized
     */
    public void validateAccess(Long userId, String action, String departmentCode) {
        boolean hasAccess = switch (action.toUpperCase()) {
            case "CREATE" -> canCreate(userId, departmentCode);
            case "READ", "VIEW" -> canRead(userId, departmentCode);
            case "UPDATE" -> canUpdate(userId, departmentCode);
            case "DELETE" -> canDelete(userId, departmentCode);
            default -> throw new RuntimeException("Invalid action: " + action);
        };

        if (!hasAccess) {
            log.warn("Access denied: User {} cannot {} in department {}",
                    userId, action, departmentCode);
            throw new RuntimeException(
                    String.format("Access denied: Cannot %s in %s department",
                            action.toLowerCase(), departmentCode));
        }
    }

    /**
     * Check if department exists
     */
    public boolean departmentExists(String departmentCode) {
        return departmentRepository.existsByDepartmentCode(departmentCode);
    }

    /**
     * Get department by code
     */
    public Department getDepartment(String departmentCode) {
        return departmentRepository.findByDepartmentCode(departmentCode)
                .orElseThrow(() -> new RuntimeException("Department not found: " + departmentCode));
    }
}
