package com.hospital.hms.module.opd.repository;

import com.hospital.hms.module.opd.entity.OpdVisit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface OpdVisitRepository extends JpaRepository<OpdVisit, Long> {

    List<OpdVisit> findByPatientId(Long patientId);

    List<OpdVisit> findByDoctorIdAndVisitDate(Long doctorId, LocalDate visitDate);

    Optional<OpdVisit> findByAppointmentId(Long appointmentId);

    List<OpdVisit> findByPatientIdOrderByVisitDateDesc(Long patientId);

    List<OpdVisit> findByAppointment_Id(Long appointmentId);

    List<OpdVisit> findByPatient_Hospital_IdOrderByVisitDateDesc(Long hospitalId);

}