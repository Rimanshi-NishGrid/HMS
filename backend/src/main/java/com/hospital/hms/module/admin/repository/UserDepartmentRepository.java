package com.hospital.hms.module.admin.repository;

import com.hospital.hms.module.admin.entity.UserDepartment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserDepartmentRepository extends JpaRepository<UserDepartment, Long> {

    @Query("SELECT ud FROM UserDepartment ud JOIN FETCH ud.department WHERE ud.user.id = :userId")
    List<UserDepartment> findByUser_Id(@Param("userId") Long userId);

    List<UserDepartment> findByDepartment_Id(Long departmentId);

    Optional<UserDepartment> findByUser_IdAndDepartment_Id(Long userId, Long departmentId);

    @Query("SELECT CASE WHEN COUNT(ud) > 0 THEN true ELSE false END " +
            "FROM UserDepartment ud " +
            "WHERE ud.user.id = :userId " +
            "AND ud.department.departmentCode = :departmentCode " +
            "AND ud.canDelete = true")
    boolean hasDeletePermission(@Param("userId") Long userId,
                               @Param("departmentCode") String departmentCode);

    @Modifying
    @Query("DELETE FROM UserDepartment ud WHERE ud.user.id = :userId")
    void deleteByUser_Id(@Param("userId") Long userId);
}
