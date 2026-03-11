package com.hospital.hms.module.lab.repository;

import com.hospital.hms.module.lab.entity.LabResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LabResultRepository extends JpaRepository<LabResult, Long> {

    Optional<LabResult> findByLabOrderItemId(Long labOrderItemId);

    List<LabResult> findByStatus(String status);
    
    @Query("SELECT lr FROM LabResult lr JOIN lr.labOrderItem loi JOIN loi.labOrder lo WHERE lo.patient.id = :patientId")
    List<LabResult> findByPatientId(@Param("patientId") Long patientId);

    @Query("SELECT COUNT(lr) FROM LabResult lr")
    Long countAll();
}