package com.hospital.hms.module.daycare.service;

import com.hospital.hms.module.daycare.dto.*;
import com.hospital.hms.module.daycare.entity.DayCare;
import com.hospital.hms.module.daycare.repository.DayCareRepository;
import com.hospital.hms.module.doctor.repository.DoctorRepository;
import com.hospital.hms.module.patient.repository.PatientRepository;
import com.hospital.hms.module.auth.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class DayCareService {

    private final DayCareRepository dayCareRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final UserRepository userRepository;

    public DayCareDto admitPatient(Long userId, DayCareRequest request) {
        log.info("Admitting patient to day care: patientId={}, doctorId={}, userId={}", 
                request.getPatientId(), request.getDoctorId(), userId);

        var patient = patientRepository.findById(request.getPatientId())
                .orElseThrow(() -> new RuntimeException("Patient not found with ID: " + request.getPatientId()));

        var doctor = doctorRepository.findById(request.getDoctorId())
                .orElseThrow(() -> new RuntimeException("Doctor not found with ID: " + request.getDoctorId()));

        var admittedBy = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with ID: " + userId));

        String dayCareNumber = generateDayCareNumber();

        DayCare dayCare = DayCare.builder()
                .dayCareNumber(dayCareNumber)
                .patient(patient)
                .doctor(doctor)
                .admissionDate(LocalDate.now())
                .admissionTime(LocalDateTime.now())
                .procedureType(request.getProcedureType())
                .chiefComplaint(request.getChiefComplaint())
                .totalCharges(request.getTotalCharges())
                .notes(request.getNotes())
                .status("ADMITTED")
                .paymentStatus("PENDING")
                .admittedBy(admittedBy)
                .build();

        dayCare = dayCareRepository.save(dayCare);
        log.info("Patient admitted successfully with day care number: {}", dayCareNumber);

        return convertToDto(dayCare);
    }

    public DayCareDto enterDiagnosis(Long dayCareId, DiagnosisRequest request) {
        log.info("Entering diagnosis for day care ID: {}", dayCareId);

        DayCare dayCare = dayCareRepository.findById(dayCareId)
                .orElseThrow(() -> new RuntimeException("Day care record not found with ID: " + dayCareId));

        dayCare.setMedicalHistory(request.getMedicalHistory());
        dayCare.setDrugHistory(request.getDrugHistory());
        dayCare.setOnExamination(request.getOnExamination());
        dayCare.setDiagnosis(request.getDiagnosis());
        dayCare.setTreatmentGiven(request.getTreatmentGiven());
        dayCare.setAdvice(request.getAdvice());
        dayCare.setPrescription(request.getPrescription());

        dayCare = dayCareRepository.save(dayCare);
        log.info("Diagnosis entered successfully for day care ID: {}", dayCareId);

        return convertToDto(dayCare);
    }

    public DayCareDto dischargePatient(Long dayCareId, Long userId, DischargeRequest request) {
        log.info("Discharging patient from day care ID: {} by user: {}", dayCareId, userId);

        DayCare dayCare = dayCareRepository.findById(dayCareId)
                .orElseThrow(() -> new RuntimeException("Day care record not found with ID: " + dayCareId));

        var dischargedBy = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with ID: " + userId));

        dayCare.setDischargeDate(LocalDate.now());
        dayCare.setDischargeTime(LocalDateTime.now());
        dayCare.setDischargeSummary(request.getDischargeSummary());
        dayCare.setFollowUpDate(request.getFollowUpDate());
        dayCare.setStatus("DISCHARGED");
        dayCare.setPaymentStatus(request.getPaymentStatus());
        dayCare.setTotalCharges(request.getTotalCharges());
        dayCare.setDischargedBy(dischargedBy);

        dayCare = dayCareRepository.save(dayCare);
        log.info("Patient discharged successfully from day care ID: {}", dayCareId);

        return convertToDto(dayCare);
    }

    public List<DayCareDto> getActiveAdmissions() {
        log.info("Fetching active day care admissions");
        
        List<DayCare> activeAdmissions = dayCareRepository.findActiveAdmissions();
        
        return activeAdmissions.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public DayCareDto getById(Long id) {
        log.info("Fetching day care record by ID: {}", id);
        
        DayCare dayCare = dayCareRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Day care record not found with ID: " + id));
        
        return convertToDto(dayCare);
    }

    public List<DayCareDto> getAdmissionsByPatient(Long patientId) {
        log.info("Fetching day care admissions for patient ID: {}", patientId);
        
        List<DayCare> admissions = dayCareRepository.findByPatientId(patientId);
        
        return admissions.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public List<DayCareDto> getAdmissionsByDateRange(LocalDate startDate, LocalDate endDate) {
        log.info("Fetching day care admissions from {} to {}", startDate, endDate);
        
        List<DayCare> admissions = dayCareRepository.findByAdmissionDateBetween(startDate, endDate);
        
        return admissions.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    private String generateDayCareNumber() {
        String datePrefix = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        Long count = dayCareRepository.countByAdmissionDate(LocalDate.now()) + 1;
        return String.format("DC%s%03d", datePrefix, count);
    }

    private DayCareDto convertToDto(DayCare dayCare) {
        return DayCareDto.builder()
                .id(dayCare.getId())
                .dayCareNumber(dayCare.getDayCareNumber())
                .patientId(dayCare.getPatient().getId())
                .patientName(dayCare.getPatient().getFirstName() + " " + dayCare.getPatient().getLastName())
                .patientUhid(dayCare.getPatient().getUhid())
                .doctorId(dayCare.getDoctor().getId())
                .doctorName(dayCare.getDoctor().getUser().getFirstName() + " " + dayCare.getDoctor().getUser().getLastName())
                .admissionDate(dayCare.getAdmissionDate())
                .admissionTime(dayCare.getAdmissionTime())
                .dischargeDate(dayCare.getDischargeDate())
                .dischargeTime(dayCare.getDischargeTime())
                .procedureType(dayCare.getProcedureType())
                .chiefComplaint(dayCare.getChiefComplaint())
                .medicalHistory(dayCare.getMedicalHistory())
                .drugHistory(dayCare.getDrugHistory())
                .onExamination(dayCare.getOnExamination())
                .diagnosis(dayCare.getDiagnosis())
                .treatmentGiven(dayCare.getTreatmentGiven())
                .advice(dayCare.getAdvice())
                .prescription(dayCare.getPrescription())
                .dischargeSummary(dayCare.getDischargeSummary())
                .followUpDate(dayCare.getFollowUpDate())
                .status(dayCare.getStatus())
                .totalCharges(dayCare.getTotalCharges())
                .paymentStatus(dayCare.getPaymentStatus())
                .admittedByName(dayCare.getAdmittedBy() != null ? dayCare.getAdmittedBy().getFirstName() + " " + dayCare.getAdmittedBy().getLastName() : null)
                .dischargedByName(dayCare.getDischargedBy() != null ? dayCare.getDischargedBy().getFirstName() + " " + dayCare.getDischargedBy().getLastName() : null)
                .notes(dayCare.getNotes())
                .build();
    }
}