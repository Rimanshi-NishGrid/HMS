package com.hospital.hms.module.daycare.repository;

import com.hospital.hms.module.daycare.entity.DayCare;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface DayCareRepository extends JpaRepository<DayCare, Long> {

    @Query("SELECT d FROM DayCare d WHERE d.status = 'ADMITTED'")
    List<DayCare> findActiveAdmissions();

    List<DayCare> findByPatientId(Long patientId);

    List<DayCare> findByAdmissionDateBetween(LocalDate startDate, LocalDate endDate);

    Long countByAdmissionDate(LocalDate admissionDate);
}
