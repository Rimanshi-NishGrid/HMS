package com.hospital.hms.module.ipd.repository;

import com.hospital.hms.module.ipd.entity.Admission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface AdmissionRepository extends JpaRepository<Admission, Long> {
    
    Optional<Admission> findByAdmissionNumber(String admissionNumber);
    
    @Query("SELECT a FROM Admission a " +
           "LEFT JOIN FETCH a.patient " +
           "LEFT JOIN FETCH a.doctor d " +
           "LEFT JOIN FETCH d.user " +
           "LEFT JOIN FETCH a.bed b " +
           "LEFT JOIN FETCH b.ward " +
           "WHERE a.patient.id = :patientId")
    List<Admission> findByPatientId(@Param("patientId") Long patientId);
    
    List<Admission> findByDoctorId(Long doctorId);
    
    @Query("SELECT a FROM Admission a " +
           "LEFT JOIN FETCH a.patient " +
           "LEFT JOIN FETCH a.doctor d " +
           "LEFT JOIN FETCH d.user " +
           "LEFT JOIN FETCH a.bed b " +
           "LEFT JOIN FETCH b.ward " +
           "WHERE a.status = :status")
    List<Admission> findByStatus(@Param("status") String status);
    
    List<Admission> findByAdmissionDateBetween(LocalDate startDate, LocalDate endDate);
    
    @Query("SELECT a FROM Admission a WHERE a.bed.ward.id = :wardId AND a.status = 'ADMITTED'")
    List<Admission> findActiveAdmissionsByWard(@Param("wardId") Long wardId);
    
    @Query("SELECT COUNT(a) FROM Admission a WHERE a.status = 'ADMITTED'")
    Long countActiveAdmissions();
    
    @Query("SELECT COUNT(a) FROM Admission a")
    Long countAll();
    
    @Query("SELECT a FROM Admission a " +
           "LEFT JOIN FETCH a.patient " +
           "LEFT JOIN FETCH a.doctor d " +
           "LEFT JOIN FETCH d.user " +
           "LEFT JOIN FETCH a.bed b " +
           "LEFT JOIN FETCH b.ward " +
           "WHERE a.id = :id")
    Optional<Admission> findByIdWithDetails(@Param("id") Long id);
}