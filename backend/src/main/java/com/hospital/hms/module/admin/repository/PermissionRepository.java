package com.hospital.hms.module.admin.repository;

import com.hospital.hms.module.admin.entity.Permission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PermissionRepository extends JpaRepository<Permission, Long> {
    Optional<Permission> findByModuleAndAction(String module, String action);
    List<Permission> findByModule(String module);
    List<Permission> findByIsActiveTrue();
}
