package com.hospital.hms.module.opd.repository;

import com.hospital.hms.module.opd.entity.VitalSigns;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface VitalSignsRepository extends JpaRepository<VitalSigns, Long> {

    List<VitalSigns> findByPatientIdOrderByCreatedAtDesc(Long patientId);
}