package com.hospital.hms.module.patient.repository;

import com.hospital.hms.module.patient.entity.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PatientRepository extends JpaRepository<Patient, Long> {

    Optional<Patient> findByUhid(String uhid);

    boolean existsByUhid(String uhid);

    boolean existsByPhone(String phone);

    List<Patient> findByHospitalId(Long hospitalId);

    @Query("SELECT p FROM Patient p WHERE p.hospital.id = :hospitalId " +
            "AND (LOWER(p.firstName) LIKE LOWER(CONCAT('%', :search, '%')) " +
            "OR LOWER(p.lastName) LIKE LOWER(CONCAT('%', :search, '%')) " +
            "OR LOWER(p.uhid) LIKE LOWER(CONCAT('%', :search, '%')) " +
            "OR LOWER(p.phone) LIKE LOWER(CONCAT('%', :search, '%')))")
    List<Patient> searchPatients(@Param("hospitalId") Long hospitalId,
                                 @Param("search") String search);

    @Query("SELECT COUNT(p) FROM Patient p WHERE p.hospital.id = :hospitalId")
    Long countByHospitalId(@Param("hospitalId") Long hospitalId);

    @Query(value = "SELECT MAX(CAST(uhid AS INTEGER)) FROM hms.patients WHERE hospital_id = :hospitalId " +
            "AND uhid ~ '^[0-9]+$'", nativeQuery = true)
    Integer findMaxNumericUhidByHospitalId(@Param("hospitalId") Long hospitalId);
}