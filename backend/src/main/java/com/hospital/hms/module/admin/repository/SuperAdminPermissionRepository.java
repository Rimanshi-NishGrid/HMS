package com.hospital.hms.module.admin.repository;

import com.hospital.hms.module.admin.entity.SuperAdminPermission;
import com.hospital.hms.module.auth.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SuperAdminPermissionRepository extends JpaRepository<SuperAdminPermission, Long> {
    
    List<SuperAdminPermission> findByUserAndIsActiveTrue(User user);
    
    List<SuperAdminPermission> findByUser(User user);
    
    List<SuperAdminPermission> findByUser_Id(Long userId);
    
    void deleteByUser_Id(Long userId);
    
    @Query("SELECT sap FROM SuperAdminPermission sap " +
           "WHERE sap.user = :user " +
           "AND sap.permission.module = :module " +
           "AND sap.isActive = true")
    List<SuperAdminPermission> findByUserAndModule(@Param("user") User user, 
                                                    @Param("module") String module);
    
    @Query("SELECT sap FROM SuperAdminPermission sap " +
           "WHERE sap.user = :user " +
           "AND sap.permission.module = :module " +
           "AND sap.permission.action = :action " +
           "AND sap.isActive = true")
    List<SuperAdminPermission> findByUserAndModuleAndAction(@Param("user") User user,
                                                             @Param("module") String module,
                                                             @Param("action") String action);
}
