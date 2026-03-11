package com.hospital.hms.module.admin.service;

import com.hospital.hms.common.enums.UserStatus;
import com.hospital.hms.common.security.AuthorizationService;
import com.hospital.hms.module.admin.dto.DepartmentAssignmentDto;
import com.hospital.hms.module.admin.dto.SubAdminRequest;
import com.hospital.hms.module.admin.entity.Department;
import com.hospital.hms.module.admin.entity.UserDepartment;
import com.hospital.hms.module.admin.repository.DepartmentRepository;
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
public class SubAdminService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final HospitalRepository hospitalRepository;
    private final DepartmentRepository departmentRepository;
    private final UserDepartmentRepository userDepartmentRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthorizationService authorizationService;

    @Transactional
    public UserResponse createSubAdmin(Long superAdminId, Long hospitalId, SubAdminRequest request) {
        log.info("Creating Sub Admin by Super Admin: {}", superAdminId);

        if (!authorizationService.isSuperAdmin(superAdminId)) {
            throw new RuntimeException("Only Super Admin can create Sub Admins");
        }

        Hospital hospital = hospitalRepository.findById(hospitalId)
                .orElseThrow(() -> new RuntimeException("Hospital not found"));

        if (userRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("Username already exists");
        }

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already exists");
        }

        User superAdmin = userRepository.findById(superAdminId)
                .orElseThrow(() -> new RuntimeException("Super Admin not found"));

        Role subAdminRole = roleRepository.findByRoleName("SUB_ADMIN")
                .orElseThrow(() -> new RuntimeException("SUB_ADMIN role not found"));

        Set<Role> roles = new HashSet<>();
        roles.add(subAdminRole);

        User subAdmin = User.builder()
                .hospital(hospital)
                .username(request.getUsername())
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .mobile(request.getMobile() != null && !request.getMobile().isBlank() ? request.getMobile() : null)
                .status(UserStatus.ACTIVE)
                .roles(roles)
                .build();

        User savedUser = userRepository.save(subAdmin);

        for (DepartmentAssignmentDto deptDto : request.getDepartments()) {
            Department department = departmentRepository.findByDepartmentCode(deptDto.getDepartmentCode())
                    .orElseThrow(() -> new RuntimeException("Department not found: " + deptDto.getDepartmentCode()));

            UserDepartment userDept = UserDepartment.builder()
                    .user(savedUser)
                    .department(department)
                    .canCreate(deptDto.getCanCreate() != null ? deptDto.getCanCreate() : true)
                    .canUpdate(deptDto.getCanUpdate() != null ? deptDto.getCanUpdate() : true)
                    .canDelete(false)
                    .assignedBy(superAdmin)
                    .assignedAt(LocalDateTime.now())
                    .build();

            userDepartmentRepository.save(userDept);
        }

        log.info("Sub Admin created successfully: {}", savedUser.getUsername());

        return mapToResponse(savedUser);
    }

    public List<UserResponse> getAllSubAdmins(Long hospitalId) {
        Role subAdminRole = roleRepository.findByRoleName("SUB_ADMIN")
                .orElseThrow(() -> new RuntimeException("SUB_ADMIN role not found"));

        return userRepository.findAll().stream()
                .filter(u -> u.getHospital() != null && u.getHospital().getId().equals(hospitalId))
                .filter(u -> u.getRoles().contains(subAdminRole))
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<DepartmentAssignmentDto> getSubAdminDepartments(Long subAdminId) {
        return userDepartmentRepository.findByUser_Id(subAdminId).stream()
                .map(ud -> DepartmentAssignmentDto.builder()
                        .departmentCode(ud.getDepartment().getDepartmentCode())
                        .departmentName(ud.getDepartment().getDepartmentName())
                        .canCreate(ud.getCanCreate())
                        .canUpdate(ud.getCanUpdate())
                        .canDelete(ud.getCanDelete())
                        .build())
                .collect(Collectors.toList());
    }

    @Transactional
    public void updateSubAdminDepartments(Long superAdminId, Long subAdminId,
                                         List<DepartmentAssignmentDto> departments) {

        if (!authorizationService.isSuperAdmin(superAdminId)) {
            throw new RuntimeException("Only Super Admin can update department assignments");
        }

        User subAdmin = userRepository.findById(subAdminId)
                .orElseThrow(() -> new RuntimeException("Sub Admin not found"));

        User superAdmin = userRepository.findById(superAdminId)
                .orElseThrow(() -> new RuntimeException("Super Admin not found"));

        userDepartmentRepository.deleteByUser_Id(subAdminId);

        for (DepartmentAssignmentDto deptDto : departments) {
            Department department = departmentRepository.findByDepartmentCode(deptDto.getDepartmentCode())
                    .orElseThrow(() -> new RuntimeException("Department not found: " + deptDto.getDepartmentCode()));

            UserDepartment userDept = UserDepartment.builder()
                    .user(subAdmin)
                    .department(department)
                    .canCreate(deptDto.getCanCreate() != null ? deptDto.getCanCreate() : true)
                    .canUpdate(deptDto.getCanUpdate() != null ? deptDto.getCanUpdate() : true)
                    .canDelete(false)
                    .assignedBy(superAdmin)
                    .assignedAt(LocalDateTime.now())
                    .build();

            userDepartmentRepository.save(userDept);
        }

        log.info("Updated department assignments for Sub Admin: {}", subAdminId);
    }

    @Transactional
    public void deleteSubAdmin(Long superAdminId, Long subAdminId) {
        if (!authorizationService.isSuperAdmin(superAdminId)) {
            throw new RuntimeException("Only Super Admin can delete Sub Admins");
        }

        User subAdmin = userRepository.findById(subAdminId)
                .orElseThrow(() -> new RuntimeException("Sub Admin not found"));

        userDepartmentRepository.deleteByUser_Id(subAdminId);

        subAdmin.setStatus(UserStatus.INACTIVE);
        userRepository.save(subAdmin);

        log.info("Sub Admin deactivated: {}", subAdminId);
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
