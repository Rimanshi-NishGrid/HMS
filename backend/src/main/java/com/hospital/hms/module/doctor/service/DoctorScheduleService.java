package com.hospital.hms.module.doctor.service;

import com.hospital.hms.module.doctor.dto.DoctorScheduleRequest;
import com.hospital.hms.module.doctor.dto.DoctorScheduleResponse;
import com.hospital.hms.module.doctor.entity.Doctor;
import com.hospital.hms.module.doctor.entity.DoctorSchedule;
import com.hospital.hms.module.doctor.repository.DoctorRepository;
import com.hospital.hms.module.doctor.repository.DoctorScheduleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class DoctorScheduleService {

    private final DoctorScheduleRepository scheduleRepository;
    private final DoctorRepository doctorRepository;

    @Transactional
    public DoctorScheduleResponse createSchedule(DoctorScheduleRequest request) {
        Doctor doctor = doctorRepository.findById(request.getDoctorId())
                .orElseThrow(() -> new RuntimeException("Doctor not found"));

        DoctorSchedule schedule = DoctorSchedule.builder()
                .doctor(doctor)
                .dayOfWeek(request.getDayOfWeek())
                .startTime(request.getStartTime())
                .endTime(request.getEndTime())
                .slotDurationMinutes(request.getSlotDurationMinutes() != null ? request.getSlotDurationMinutes() : 15)
                .isActive(request.getIsActive() != null ? request.getIsActive() : true)
                .build();

        DoctorSchedule saved = scheduleRepository.save(schedule);
        log.info("Doctor schedule created for doctor {} on {}", request.getDoctorId(), request.getDayOfWeek());

        return mapToResponse(saved);
    }

    public List<DoctorScheduleResponse> getSchedulesByDoctor(Long doctorId) {
        return scheduleRepository.findByDoctor_Id(doctorId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public DoctorScheduleResponse updateSchedule(Long id, DoctorScheduleRequest request) {
        DoctorSchedule schedule = scheduleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Schedule not found"));

        schedule.setDayOfWeek(request.getDayOfWeek());
        schedule.setStartTime(request.getStartTime());
        schedule.setEndTime(request.getEndTime());
        if (request.getSlotDurationMinutes() != null) {
            schedule.setSlotDurationMinutes(request.getSlotDurationMinutes());
        }
        if (request.getIsActive() != null) {
            schedule.setIsActive(request.getIsActive());
        }

        DoctorSchedule updated = scheduleRepository.save(schedule);
        return mapToResponse(updated);
    }

    @Transactional
    public void deleteSchedule(Long id) {
        scheduleRepository.deleteById(id);
        log.info("Doctor schedule deleted: {}", id);
    }

    private DoctorScheduleResponse mapToResponse(DoctorSchedule schedule) {
        return DoctorScheduleResponse.builder()
                .id(schedule.getId())
                .doctorId(schedule.getDoctor().getId())
                .dayOfWeek(schedule.getDayOfWeek())
                .startTime(schedule.getStartTime())
                .endTime(schedule.getEndTime())
                .slotDurationMinutes(schedule.getSlotDurationMinutes())
                .isActive(schedule.getIsActive())
                .build();
    }
}
