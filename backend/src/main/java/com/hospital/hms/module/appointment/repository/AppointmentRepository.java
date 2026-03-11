package com.hospital.hms.module.appointment.repository;

import com.hospital.hms.module.appointment.entity.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    List<Appointment> findByDoctor_IdAndAppointmentDate(Long doctorId, LocalDate date);

    List<Appointment> findByPatient_Id(Long patientId);

    List<Appointment> findByDoctor_IdAndAppointmentDateAndStatus(Long doctorId, LocalDate date, String status);

    Optional<Appointment> findByDoctor_IdAndAppointmentDateAndAppointmentTime(
            Long doctorId, LocalDate date, LocalTime time);

    @Query("SELECT a FROM Appointment a WHERE a.doctor.id = :doctorId AND a.appointmentDate = :date " +
            "AND a.appointmentTime = :time AND a.status NOT IN ('CANCELLED', 'NO_SHOW')")
    Optional<Appointment> findActiveAppointmentAtSlot(@Param("doctorId") Long doctorId,
                                                      @Param("date") LocalDate date,
                                                      @Param("time") LocalTime time);

    @Query("SELECT COUNT(a) FROM Appointment a WHERE a.doctor.id = :doctorId " +
            "AND a.appointmentDate = :date AND a.status != 'CANCELLED'")
    Long countAppointmentsByDoctorAndDate(@Param("doctorId") Long doctorId,
                                          @Param("date") LocalDate date);

    @Query("SELECT COUNT(a) FROM Appointment a WHERE YEAR(a.appointmentDate) = :year")
    Long countAppointmentsByYear(@Param("year") int year);

    @Query("SELECT MAX(a.consultationNumber) FROM Appointment a WHERE a.consultationNumber LIKE CONCAT(:prefix, '%')")
    String findMaxConsultationNumberByPrefix(@Param("prefix") String prefix);

    @Query("SELECT MAX(a.billNumber) FROM Appointment a WHERE a.billNumber LIKE CONCAT(:prefix, '%')")
    String findMaxBillNumberByPrefix(@Param("prefix") String prefix);

    List<Appointment> findByPatient_Hospital_IdOrderByAppointmentDateDesc(Long hospitalId);

    @Query("SELECT a FROM Appointment a WHERE a.patient.hospital.id = :hospitalId " +
           "AND a.status = 'SCHEDULED' " +
           "AND a.id NOT IN (SELECT COALESCE(v.appointment.id, 0) FROM OpdVisit v WHERE v.appointment IS NOT NULL)")
    List<Appointment> findScheduledAppointmentsWithoutVisits(@Param("hospitalId") Long hospitalId);

    @Query("SELECT a FROM Appointment a " +
           "JOIN FETCH a.patient p " +
           "JOIN FETCH a.doctor d " +
           "JOIN FETCH d.user " +
           "WHERE p.hospital.id = :hospitalId AND a.status = :status " +
           "ORDER BY a.appointmentDate DESC")
    List<Appointment> findByPatient_Hospital_IdAndStatusOrderByAppointmentDateDesc(
            @Param("hospitalId") Long hospitalId, 
            @Param("status") String status);


    @Query("SELECT COUNT(a) FROM Appointment a WHERE a.patient.hospital.id = :hospitalId " +
           "AND a.status = :status")
    Long countByHospitalAndStatus(@Param("hospitalId") Long hospitalId, @Param("status") String status);

    @Query("SELECT COUNT(a) FROM Appointment a WHERE a.patient.hospital.id = :hospitalId " +
           "AND a.paymentMethod = :paymentMethod")
    Long countByHospitalAndPaymentMethod(@Param("hospitalId") Long hospitalId,
                                         @Param("paymentMethod") String paymentMethod);


    Long countByPatient_Hospital_Id(Long hospitalId);

    // Get all appointments for a doctor (to find all patients)
    List<Appointment> findByDoctor_Id(Long doctorId);

}
