package com.hospital.hms.module.doctor.repository;

import com.hospital.hms.module.doctor.entity.DoctorSchedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DoctorScheduleRepository extends JpaRepository<DoctorSchedule, Long> {

    List<DoctorSchedule> findByDoctor_Id(Long doctorId);

    List<DoctorSchedule> findByDoctor_IdAndDayOfWeek(Long doctorId, String dayOfWeek);

    List<DoctorSchedule> findByDoctor_IdAndIsActive(Long doctorId, Boolean isActive);
}
