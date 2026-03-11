package com.hospital.hms.module.admin.service;

import com.hospital.hms.module.admin.entity.Department;
import com.hospital.hms.module.admin.repository.DepartmentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class DepartmentService {

    private final DepartmentRepository departmentRepository;

    public List<Department> getAllDepartments() {
        return departmentRepository.findAll();
    }

    public List<Department> getActiveDepartments() {
        return departmentRepository.findByIsActive(true);
    }

    public Department getDepartmentById(Long id) {
        return departmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Department not found"));
    }

    public Department getDepartmentByCode(String code) {
        return departmentRepository.findByDepartmentCode(code)
                .orElseThrow(() -> new RuntimeException("Department not found: " + code));
    }
}
