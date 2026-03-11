package com.hospital.hms.module.admin.repository;

import com.hospital.hms.module.admin.entity.Department;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DepartmentRepository extends JpaRepository<Department, Long> {
    Optional<Department> findByDepartmentCode(String departmentCode);
    List<Department> findByIsActive(Boolean isActive);
    boolean existsByDepartmentCode(String departmentCode);
}
