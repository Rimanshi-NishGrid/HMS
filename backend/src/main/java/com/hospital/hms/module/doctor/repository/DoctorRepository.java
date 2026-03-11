package com.hospital.hms.module.doctor.repository;

import com.hospital.hms.module.doctor.entity.Doctor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DoctorRepository extends JpaRepository<Doctor, Long> {

    @Query("SELECT d FROM Doctor d JOIN FETCH d.user WHERE d.user.id = :userId")
    Optional<Doctor> findByUser_Id(@Param("userId") Long userId);

    @Query("SELECT d FROM Doctor d JOIN FETCH d.user ORDER BY d.id ASC")
    List<Doctor> findAllByOrderByIdAsc();

    @Query("SELECT d FROM Doctor d JOIN FETCH d.user WHERE d.user.hospital.id = :hospitalId")
    List<Doctor> findAllDoctorsByHospital(@Param("hospitalId") Long hospitalId);

    @Query("SELECT d FROM Doctor d JOIN FETCH d.user WHERE d.user.hospital.id = :hospitalId AND d.isAvailable = true")
    List<Doctor> findAvailableDoctorsByHospital(@Param("hospitalId") Long hospitalId);

    @Query("SELECT d FROM Doctor d JOIN FETCH d.user WHERE d.specialization = :specialization AND d.isAvailable = true")
    List<Doctor> findBySpecialization(@Param("specialization") String specialization);
}
