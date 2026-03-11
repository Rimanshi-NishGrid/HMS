package com.hospital.hms.module.opd.repository;

import com.hospital.hms.module.opd.entity.Prescription;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PrescriptionRepository extends JpaRepository<Prescription, Long> {

    Optional<Prescription> findByPrescriptionNumber(String prescriptionNumber);

    List<Prescription> findByPatientId(Long patientId);

    List<Prescription> findByOpdVisitId(Long opdVisitId);

    @Query("SELECT COUNT(p) FROM Prescription p")
    Long countAll();


    List<Prescription> findByPatient_Hospital_IdOrderByPrescriptionDateDesc(Long hospitalId);

}