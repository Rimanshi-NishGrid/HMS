package com.hospital.hms.module.patient.service;

import com.hospital.hms.module.hospital.entity.Hospital;
import com.hospital.hms.module.hospital.repository.HospitalRepository;
import com.hospital.hms.module.patient.dto.PatientRequest;
import com.hospital.hms.module.patient.dto.PatientResponse;
import com.hospital.hms.module.patient.entity.Patient;
import com.hospital.hms.module.patient.repository.PatientRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.Period;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class PatientService {

    private final PatientRepository patientRepository;
    private final HospitalRepository hospitalRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public PatientResponse registerPatient(Long hospitalId, PatientRequest request) {
        log.info("Registering new patient: {} {}", request.getFirstName(), request.getLastName());

        // Validate hospital exists
        Hospital hospital = hospitalRepository.findById(hospitalId)
                .orElseThrow(() -> new RuntimeException("Hospital not found"));

        // Check if phone already exists
        if (patientRepository.existsByPhone(request.getPhone())) {
            throw new RuntimeException("Phone number already registered");
        }

        // Generate UHID
        String uhid = generateUhid(hospital);

        // Create patient entity
        Patient patient = Patient.builder()
                .hospital(hospital)
                .uhid(uhid)
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .dateOfBirth(request.getDateOfBirth())
                .gender(request.getGender())
                .bloodGroup(request.getBloodGroup())
                .phone(request.getPhone())
                .email(request.getEmail())
                .address(request.getAddress())
                .city(request.getCity())
                .state(request.getState())
                .pincode(request.getPincode())
                .emergencyContactName(request.getEmergencyContactName())
                .emergencyContactPhone(request.getEmergencyContactPhone())
                .status("ACTIVE")
                .build();

        // Set password if provided (for patient portal)
        if (request.getPassword() != null && !request.getPassword().isEmpty()) {
            patient.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        }

        Patient saved = patientRepository.save(patient);
        log.info("Patient registered successfully with UHID: {}", uhid);

        return mapToResponse(saved);
    }

    public PatientResponse getPatientById(Long id) {
        Patient patient = patientRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Patient not found"));
        return mapToResponse(patient);
    }

    public PatientResponse getPatientByUhid(String uhid) {
        Patient patient = patientRepository.findByUhid(uhid)
                .orElseThrow(() -> new RuntimeException("Patient not found"));
        return mapToResponse(patient);
    }

    public List<PatientResponse> getAllPatients(Long hospitalId) {
        List<Patient> patients = patientRepository.findByHospitalId(hospitalId);
        return patients.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<PatientResponse> searchPatients(Long hospitalId, String search) {
        List<Patient> patients = patientRepository.searchPatients(hospitalId, search);
        return patients.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public PatientResponse updatePatient(Long id, PatientRequest request) {
        Patient patient = patientRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Patient not found"));

        // Update fields
        patient.setFirstName(request.getFirstName());
        patient.setLastName(request.getLastName());
        patient.setDateOfBirth(request.getDateOfBirth());
        patient.setGender(request.getGender());
        patient.setBloodGroup(request.getBloodGroup());
        patient.setEmail(request.getEmail());
        patient.setAddress(request.getAddress());
        patient.setCity(request.getCity());
        patient.setState(request.getState());
        patient.setPincode(request.getPincode());
        patient.setEmergencyContactName(request.getEmergencyContactName());
        patient.setEmergencyContactPhone(request.getEmergencyContactPhone());

        Patient updated = patientRepository.save(patient);
        log.info("Patient updated: {}", updated.getUhid());

        return mapToResponse(updated);
    }

    @Transactional
    public void deletePatient(Long id) {
        Patient patient = patientRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Patient not found"));

        patient.setStatus("INACTIVE");
        patientRepository.save(patient);
        log.info("Patient deactivated: {}", patient.getUhid());
    }

    public Long getPatientCount(Long hospitalId) {
        return patientRepository.countByHospitalId(hospitalId);
    }

    // Generate UHID format: 0001, 0002, 0003, etc.
    // Thread-safe implementation with retry mechanism
    private synchronized String generateUhid(Hospital hospital) {
        int maxRetries = 10;
        for (int attempt = 0; attempt < maxRetries; attempt++) {
            // Get the maximum numeric UHID and increment
            Integer maxUhid = patientRepository.findMaxNumericUhidByHospitalId(hospital.getId());
            int nextNumber = (maxUhid != null ? maxUhid : 0) + 1 + attempt;
            String uhid = String.format("%04d", nextNumber);
            
            // Check if UHID already exists
            if (!patientRepository.existsByUhid(uhid)) {
                return uhid;
            }
            
            log.warn("UHID {} already exists, retrying... (attempt {}/{})", 
                    uhid, attempt + 1, maxRetries);
        }
        
        // Fallback: use timestamp-based UHID if all retries fail
        String fallbackUhid = String.format("%d", System.currentTimeMillis() % 10000);
        log.error("Failed to generate sequential UHID after {} attempts, using fallback: {}", 
                maxRetries, fallbackUhid);
        return fallbackUhid;
    }

    private PatientResponse mapToResponse(Patient patient) {
        Integer age = null;
        if (patient.getDateOfBirth() != null) {
            age = Period.between(patient.getDateOfBirth(), LocalDate.now()).getYears();
        }

        return PatientResponse.builder()
                .id(patient.getId())
                .uhid(patient.getUhid())
                .firstName(patient.getFirstName())
                .lastName(patient.getLastName())
                .dateOfBirth(patient.getDateOfBirth())
                .age(age)
                .gender(patient.getGender())
                .bloodGroup(patient.getBloodGroup())
                .phone(patient.getPhone())
                .email(patient.getEmail())
                .address(patient.getAddress())
                .city(patient.getCity())
                .state(patient.getState())
                .pincode(patient.getPincode())
                .emergencyContactName(patient.getEmergencyContactName())
                .emergencyContactPhone(patient.getEmergencyContactPhone())
                .status(patient.getStatus())
                .createdAt(patient.getCreatedAt())
                .build();
    }
}