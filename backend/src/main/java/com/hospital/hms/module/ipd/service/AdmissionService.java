// Hello World
package com.hospital.hms.module.ipd.service;

import com.hospital.hms.module.auth.entity.User;
import com.hospital.hms.module.auth.repository.UserRepository;
import com.hospital.hms.module.doctor.entity.Doctor;
import com.hospital.hms.module.doctor.repository.DoctorRepository;
import com.hospital.hms.module.ipd.dto.*;
import com.hospital.hms.module.ipd.entity.Admission;
import com.hospital.hms.module.ipd.entity.Bed;
import com.hospital.hms.module.ipd.entity.Ward;
import com.hospital.hms.module.ipd.repository.AdmissionRepository;
import com.hospital.hms.module.ipd.repository.BedRepository;
import com.hospital.hms.module.patient.entity.Patient;
import com.hospital.hms.module.patient.repository.PatientRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AdmissionService {

    private final AdmissionRepository admissionRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final BedRepository bedRepository;
    private final UserRepository userRepository;

    @Transactional
    public AdmissionResponse admitPatient(Long userId, AdmissionRequest request) {
        Patient patient = patientRepository.findById(request.getPatientId())
                .orElseThrow(() -> new RuntimeException("Patient not found"));

        Doctor doctor = doctorRepository.findById(request.getDoctorId())
                .orElseThrow(() -> new RuntimeException("Doctor not found"));

        Bed bed = bedRepository.findById(request.getBedId())
                .orElseThrow(() -> new RuntimeException("Bed not found"));

        if (!"AVAILABLE".equals(bed.getStatus())) {
            throw new RuntimeException("Bed is not available");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        String admissionNumber = generateAdmissionNumber();

        Admission admission = Admission.builder()
                .admissionNumber(admissionNumber)
                .patient(patient)
                .doctor(doctor)
                .bed(bed)
                .admissionDate(request.getAdmissionDate())
                .admissionTime(LocalDateTime.now())
                .expectedDischargeDate(request.getExpectedDischargeDate())
                .admissionType(request.getAdmissionType())
                .reasonForAdmission(request.getReasonForAdmission())
                .diagnosis(request.getDiagnosis())
                .status("ADMITTED")
                .admittedBy(user)
                .notes(request.getNotes())
                .build();

        // Update bed status
        bed.setStatus("OCCUPIED");
        bedRepository.save(bed);

        // Update ward available beds
        Ward ward = bed.getWard();
        ward.setAvailableBeds(ward.getAvailableBeds() - 1);

        Admission saved = admissionRepository.save(admission);
        log.info("Patient admitted: {}", admissionNumber);

        return mapToResponse(saved);
    }

    @Transactional
    public AdmissionResponse transferBed(Long admissionId, TransferRequest request) {
        Admission admission = admissionRepository.findById(admissionId)
                .orElseThrow(() -> new RuntimeException("Admission not found"));

        if (!"ADMITTED".equals(admission.getStatus())) {
            throw new RuntimeException("Patient is not currently admitted");
        }

        Bed oldBed = admission.getBed();
        Bed newBed = bedRepository.findById(request.getNewBedId())
                .orElseThrow(() -> new RuntimeException("New bed not found"));

        if (!"AVAILABLE".equals(newBed.getStatus())) {
            throw new RuntimeException("New bed is not available");
        }

        // Free old bed
        oldBed.setStatus("AVAILABLE");
        Ward oldWard = oldBed.getWard();
        oldWard.setAvailableBeds(oldWard.getAvailableBeds() + 1);

        // Occupy new bed
        newBed.setStatus("OCCUPIED");
        Ward newWard = newBed.getWard();
        newWard.setAvailableBeds(newWard.getAvailableBeds() - 1);

        admission.setBed(newBed);
        admission.setNotes((admission.getNotes() != null ? admission.getNotes() : "") + 
                "\nTransferred from " + oldBed.getBedNumber() + " to " + newBed.getBedNumber() + 
                ". Reason: " + request.getReason());

        bedRepository.save(oldBed);
        bedRepository.save(newBed);
        Admission saved = admissionRepository.save(admission);

        log.info("Bed transferred for admission: {}", admission.getAdmissionNumber());
        return mapToResponse(saved);
    }

    @Transactional
    public AdmissionResponse dischargePatient(Long admissionId, Long userId, DischargeRequest request) {
        Admission admission = admissionRepository.findById(admissionId)
                .orElseThrow(() -> new RuntimeException("Admission not found"));

        if (!"ADMITTED".equals(admission.getStatus())) {
            throw new RuntimeException("Patient is not currently admitted");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        admission.setActualDischargeDate(request.getDischargeDate());
        admission.setDischargeTime(LocalDateTime.now());
        admission.setDischargeSummary(request.getDischargeSummary());
        admission.setDischargeInstructions(request.getDischargeInstructions());
        admission.setStatus("DISCHARGED");
        admission.setDischargedBy(user);

        // Free bed
        Bed bed = admission.getBed();
        bed.setStatus("AVAILABLE");
        Ward ward = bed.getWard();
        ward.setAvailableBeds(ward.getAvailableBeds() + 1);

        bedRepository.save(bed);
        Admission saved = admissionRepository.save(admission);

        log.info("Patient discharged: {}", admission.getAdmissionNumber());
        return mapToResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<AdmissionResponse> getActiveAdmissions() {
        return admissionRepository.findByStatus("ADMITTED").stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<AdmissionResponse> getAdmissionsByPatient(Long patientId) {
        return admissionRepository.findByPatientId(patientId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public AdmissionResponse getAdmissionById(Long id) {
        Admission admission = admissionRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new RuntimeException("Admission not found"));
        return mapToResponse(admission);
    }

    private String generateAdmissionNumber() {
        Long count = admissionRepository.countAll();
        return String.format("ADM%06d", count + 1);
    }

    private AdmissionResponse mapToResponse(Admission admission) {
        return AdmissionResponse.builder()
                .id(admission.getId())
                .admissionNumber(admission.getAdmissionNumber())
                .patientId(admission.getPatient().getId())
                .patientName(admission.getPatient().getFirstName() + " " + admission.getPatient().getLastName())
                .patientUhid(admission.getPatient().getUhid())
                .doctorId(admission.getDoctor().getId())
                .doctorName(admission.getDoctor().getUser().getFirstName() + " " + admission.getDoctor().getUser().getLastName())
                .bedId(admission.getBed().getId())
                .bedNumber(admission.getBed().getBedNumber())
                .wardName(admission.getBed().getWard().getWardName())
                .admissionDate(admission.getAdmissionDate())
                .admissionTime(admission.getAdmissionTime())
                .expectedDischargeDate(admission.getExpectedDischargeDate())
                .actualDischargeDate(admission.getActualDischargeDate())
                .admissionType(admission.getAdmissionType())
                .reasonForAdmission(admission.getReasonForAdmission())
                .diagnosis(admission.getDiagnosis())
                .status(admission.getStatus())
                .dischargeSummary(admission.getDischargeSummary())
                .dischargeInstructions(admission.getDischargeInstructions())
                .notes(admission.getNotes())
                .build();
    }
}