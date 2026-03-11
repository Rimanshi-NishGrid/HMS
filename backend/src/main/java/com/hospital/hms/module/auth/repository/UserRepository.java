package com.hospital.hms.module.auth.repository;

import com.hospital.hms.module.auth.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
    Optional<User> findByEmail(String email);
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);

    @Query("SELECT DISTINCT u FROM User u JOIN FETCH u.roles r JOIN FETCH u.hospital h WHERE h.id = :hospitalId AND r.roleName = :roleName")
    List<User> findByHospitalIdAndRoleName(@Param("hospitalId") Long hospitalId, @Param("roleName") String roleName);
}
