package com.hospital.hms.module.admin.service;

import com.hospital.hms.common.enums.UserStatus;
import com.hospital.hms.module.admin.dto.CreateSuperAdminRequest;
import com.hospital.hms.module.admin.entity.Department;
import com.hospital.hms.module.admin.entity.FeatureToggle;
import com.hospital.hms.module.admin.entity.UserDepartment;
import com.hospital.hms.module.admin.repository.DepartmentRepository;
import com.hospital.hms.module.admin.repository.FeatureToggleRepository;
import com.hospital.hms.module.admin.repository.UserDepartmentRepository;
import com.hospital.hms.module.auth.dto.UserResponse;
import com.hospital.hms.module.auth.entity.Role;
import com.hospital.hms.module.auth.entity.User;
import com.hospital.hms.module.auth.repository.RoleRepository;
import com.hospital.hms.module.auth.repository.UserRepository;
import com.hospital.hms.module.hospital.entity.Hospital;
import com.hospital.hms.module.hospital.repository.HospitalRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AdminService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final HospitalRepository hospitalRepository;
    private final DepartmentRepository departmentRepository;
    private final UserDepartmentRepository userDepartmentRepository;
    private final FeatureToggleRepository featureToggleRepository;
    private final PasswordEncoder passwordEncoder;
    private final PermissionService permissionService;

    @Transactional
    public UserResponse createSuperAdmin(Long adminId, Long hospitalId, CreateSuperAdminRequest request) {
        log.info("Creating SuperAdmin by Admin: {}", adminId);

        // Verify admin has ADMIN role
        User admin = userRepository.findById(adminId)
                .orElseThrow(() -> new RuntimeException("Admin not found"));
        
        boolean isAdmin = admin.getRoles().stream()
                .anyMatch(r -> r.getRoleName().equals("ADMIN"));
        
        if (!isAdmin) {
            throw new RuntimeException("Only Primary Admin can create SuperAdmins");
        }

        Hospital hospital = hospitalRepository.findById(hospitalId)
                .orElseThrow(() -> new RuntimeException("Hospital not found"));

        if (userRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("Username already exists");
        }

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already exists");
        }

        Role superAdminRole = roleRepository.findByRoleName("SUPER_ADMIN")
                .orElseThrow(() -> new RuntimeException("SUPER_ADMIN role not found"));

        Set<Role> roles = new HashSet<>();
        roles.add(superAdminRole);

        User superAdmin = User.builder()
                .hospital(hospital)
                .username(request.getUsername())
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .mobile(request.getMobile())
                .status(UserStatus.ACTIVE)
                .roles(roles)
                .build();

        User savedUser = userRepository.save(superAdmin);

        // Assign departments
        for (Long deptId : request.getDepartmentIds()) {
            Department department = departmentRepository.findById(deptId)
                    .orElseThrow(() -> new RuntimeException("Department not found: " + deptId));

            UserDepartment userDept = UserDepartment.builder()
                    .user(savedUser)
                    .department(department)
                    .canCreate(true)
                    .canUpdate(true)
                    .canDelete(true)
                    .assignedBy(admin)
                    .assignedAt(LocalDateTime.now())
                    .build();

            userDepartmentRepository.save(userDept);
        }

        // Assign permissions
        if (request.getPermissionIds() != null && !request.getPermissionIds().isEmpty()) {
            permissionService.assignPermissionsToSuperAdmin(
                    savedUser.getId(), 
                    request.getPermissionIds(), 
                    request.getDepartmentIds(), 
                    adminId
            );
        }

        // Enable features
        if (request.getEnabledFeatures() != null) {
            for (String featureName : request.getEnabledFeatures()) {
                FeatureToggle toggle = FeatureToggle.builder()
                        .user(savedUser)
                        .featureName(featureName)
                        .isEnabled(true)
                        .description("Feature enabled for SuperAdmin")
                        .build();
                featureToggleRepository.save(toggle);
            }
        }

        log.info("SuperAdmin created successfully: {}", savedUser.getUsername());

        return mapToResponse(savedUser);
    }

    public List<UserResponse> getAllSuperAdmins(Long hospitalId) {
        return userRepository.findByHospitalIdAndRoleName(hospitalId, "SUPER_ADMIN").stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<UserResponse> getAllUsers(Long hospitalId) {
        return userRepository.findAll().stream()
                .filter(u -> u.getHospital() != null && u.getHospital().getId().equals(hospitalId))
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public void toggleUserAccess(Long adminId, Long userId, boolean enable) {
        User admin = userRepository.findById(adminId)
                .orElseThrow(() -> new RuntimeException("Admin not found"));
        
        boolean isAdmin = admin.getRoles().stream()
                .anyMatch(r -> r.getRoleName().equals("ADMIN"));
        
        if (!isAdmin) {
            throw new RuntimeException("Only Primary Admin can toggle user access");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setStatus(enable ? UserStatus.ACTIVE : UserStatus.INACTIVE);
        userRepository.save(user);

        log.info("User {} access {}", userId, enable ? "enabled" : "disabled");
    }

    @Transactional
    public void toggleFeature(Long adminId, Long superAdminId, String featureName, boolean enable) {
        User admin = userRepository.findById(adminId)
                .orElseThrow(() -> new RuntimeException("Admin not found"));
        
        boolean isAdmin = admin.getRoles().stream()
                .anyMatch(r -> r.getRoleName().equals("ADMIN"));
        
        if (!isAdmin) {
            throw new RuntimeException("Only Primary Admin can toggle features");
        }

        User superAdmin = userRepository.findById(superAdminId)
                .orElseThrow(() -> new RuntimeException("SuperAdmin not found"));

        FeatureToggle toggle = featureToggleRepository
                .findByUser_IdAndFeatureName(superAdminId, featureName)
                .orElseGet(() -> FeatureToggle.builder()
                        .user(superAdmin)
                        .featureName(featureName)
                        .description("Feature toggle")
                        .build());

        toggle.setIsEnabled(enable);
        featureToggleRepository.save(toggle);

        log.info("Feature {} {} for SuperAdmin {}", featureName, enable ? "enabled" : "disabled", superAdminId);
    }

    public List<String> getSuperAdminFeatures(Long superAdminId) {
        return featureToggleRepository.findByUser_Id(superAdminId).stream()
                .filter(FeatureToggle::getIsEnabled)
                .map(FeatureToggle::getFeatureName)
                .collect(Collectors.toList());
    }

    private UserResponse mapToResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .mobile(user.getMobile())
                .status(user.getStatus())
                .roles(user.getRoles().stream()
                        .map(Role::getRoleName)
                        .collect(Collectors.toList()))
                .lastLogin(user.getLastLogin())
                .createdAt(user.getCreatedAt())
                .build();
    }
}
