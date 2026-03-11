package com.hospital.hms.module.doctor.service;

import com.hospital.hms.module.auth.entity.User;
import com.hospital.hms.module.auth.repository.UserRepository;
import com.hospital.hms.module.doctor.dto.DoctorRequest;
import com.hospital.hms.module.doctor.dto.DoctorResponse;
import com.hospital.hms.module.doctor.entity.Doctor;
import com.hospital.hms.module.doctor.repository.DoctorRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class DoctorService {

    private final DoctorRepository doctorRepository;
    private final UserRepository userRepository;

    @Transactional
    public DoctorResponse createDoctor(DoctorRequest request) {
        log.info("Creating doctor profile for user ID: {}", request.getUserId());

        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Check if doctor profile already exists
        if (doctorRepository.findByUser_Id(user.getId()).isPresent()) {
            throw new RuntimeException("Doctor profile already exists for this user");
        }

        Doctor doctor = Doctor.builder()
                .user(user)
                .specialization(request.getSpecialization())
                .qualification(request.getQualification())
                .experienceYears(request.getExperienceYears())
                .consultationFee(request.getConsultationFee())
                .registrationNumber(request.getRegistrationNumber())
                .isAvailable(request.getIsAvailable() != null ? request.getIsAvailable() : true)
                .maxAppointmentsPerDay(request.getMaxAppointmentsPerDay() != null ? request.getMaxAppointmentsPerDay() : 20)
                .build();

        Doctor saved = doctorRepository.save(doctor);
        log.info("Doctor profile created: {}", saved.getId());

        return mapToResponse(saved);
    }

    @Transactional(readOnly = true)
    public DoctorResponse getDoctorById(Long id) {
        Doctor doctor = doctorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Doctor not found"));
        return mapToResponse(doctor);
    }

    @Transactional(readOnly = true)
    public List<DoctorResponse> getAllDoctors(Long hospitalId) {
        List<Doctor> doctors = hospitalId != null
                ? doctorRepository.findAllDoctorsByHospital(hospitalId)
                : doctorRepository.findAllByOrderByIdAsc();
        return doctors.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<DoctorResponse> getDoctorsBySpecialization(String specialization) {
        List<Doctor> doctors = doctorRepository.findBySpecialization(specialization);
        return doctors.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public DoctorResponse updateDoctor(Long id, DoctorRequest request) {
        Doctor doctor = doctorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Doctor not found"));

        doctor.setSpecialization(request.getSpecialization());
        doctor.setQualification(request.getQualification());
        doctor.setExperienceYears(request.getExperienceYears());
        doctor.setConsultationFee(request.getConsultationFee());
        doctor.setRegistrationNumber(request.getRegistrationNumber());
        if (request.getIsAvailable() != null) {
            doctor.setIsAvailable(request.getIsAvailable());
        }
        if (request.getMaxAppointmentsPerDay() != null) {
            doctor.setMaxAppointmentsPerDay(request.getMaxAppointmentsPerDay());
        }

        Doctor updated = doctorRepository.save(doctor);
        log.info("Doctor updated: {}", updated.getId());

        return mapToResponse(updated);
    }

    private DoctorResponse mapToResponse(Doctor doctor) {
        User user = doctor.getUser();

        return DoctorResponse.builder()
                .id(doctor.getId())
                .userId(user.getId())
                .doctorName(user.getFirstName() + " " + user.getLastName())
                .specialization(doctor.getSpecialization())
                .qualification(doctor.getQualification())
                .experienceYears(doctor.getExperienceYears())
                .consultationFee(doctor.getConsultationFee())
                .registrationNumber(doctor.getRegistrationNumber())
                .isAvailable(doctor.getIsAvailable())
                .maxAppointmentsPerDay(doctor.getMaxAppointmentsPerDay())
                .email(user.getEmail())
                .mobile(user.getMobile())
                .build();
    }
}
