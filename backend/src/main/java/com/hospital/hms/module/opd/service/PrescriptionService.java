package com.hospital.hms.module.opd.service;

import com.hospital.hms.module.doctor.entity.Doctor;
import com.hospital.hms.module.doctor.repository.DoctorRepository;
import com.hospital.hms.module.opd.dto.PrescriptionItemDto;
import com.hospital.hms.module.opd.dto.PrescriptionRequest;
import com.hospital.hms.module.opd.dto.PrescriptionResponse;
import com.hospital.hms.module.opd.entity.OpdVisit;
import com.hospital.hms.module.opd.entity.Prescription;
import com.hospital.hms.module.opd.entity.PrescriptionItem;
import com.hospital.hms.module.opd.repository.OpdVisitRepository;
import com.hospital.hms.module.opd.repository.PrescriptionRepository;
import com.hospital.hms.module.patient.entity.Patient;
import com.hospital.hms.module.patient.repository.PatientRepository;
import com.hospital.hms.module.pharmacy.entity.Medicine;
import com.hospital.hms.module.pharmacy.repository.MedicineRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.Period;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class PrescriptionService {

    private final PrescriptionRepository prescriptionRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final MedicineRepository medicineRepository;
    private final OpdVisitRepository opdVisitRepository;

    @Transactional
    public PrescriptionResponse createPrescription(PrescriptionRequest request) {
        log.info("Creating prescription for patient: {}", request.getPatientId());

        Patient patient = patientRepository.findById(request.getPatientId())
                .orElseThrow(() -> new RuntimeException("Patient not found"));

        Doctor doctor = doctorRepository.findById(request.getDoctorId())
                .orElseThrow(() -> new RuntimeException("Doctor not found"));

        OpdVisit opdVisit = null;
        if (request.getOpdVisitId() != null) {
            opdVisit = opdVisitRepository.findById(request.getOpdVisitId())
                    .orElse(null);
        }

        // Generate prescription number
        String prescriptionNumber = generatePrescriptionNumber();

        Prescription prescription = Prescription.builder()
                .patient(patient)
                .doctor(doctor)
                .opdVisit(opdVisit)
                .prescriptionDate(request.getPrescriptionDate())
                .prescriptionNumber(prescriptionNumber)
                .specialInstructions(request.getSpecialInstructions())
                .validityDays(request.getValidityDays())
                .status("ACTIVE")
                .build();

        // Add prescription items
        for (PrescriptionItemDto itemDto : request.getItems()) {
            Medicine medicine = medicineRepository.findById(itemDto.getMedicineId())
                    .orElseThrow(() -> new RuntimeException("Medicine not found: " + itemDto.getMedicineId()));

            PrescriptionItem item = PrescriptionItem.builder()
                    .medicine(medicine)
                    .dosage(itemDto.getDosage())
                    .frequency(itemDto.getFrequency())
                    .duration(itemDto.getDuration())
                    .route(itemDto.getRoute())
                    .instructions(itemDto.getInstructions())
                    .quantity(itemDto.getQuantity())
                    .build();

            prescription.addItem(item);
        }

        Prescription saved = prescriptionRepository.save(prescription);
        log.info("Prescription created: {}", saved.getPrescriptionNumber());

        return mapToResponse(saved);
    }

    @Transactional(readOnly = true)
    public PrescriptionResponse getPrescriptionById(Long id) {
        Prescription prescription = prescriptionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Prescription not found"));
        return mapToResponse(prescription);
    }
    
    @Transactional(readOnly = true)
    public List<PrescriptionResponse> getAllPrescriptionsByHospital(Long hospitalId) {
        List<Prescription> prescriptions = prescriptionRepository.findByPatient_Hospital_IdOrderByPrescriptionDateDesc(hospitalId);
        return prescriptions.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public PrescriptionResponse getPrescriptionByNumber(String prescriptionNumber) {
        Prescription prescription = prescriptionRepository.findByPrescriptionNumber(prescriptionNumber)
                .orElseThrow(() -> new RuntimeException("Prescription not found"));
        return mapToResponse(prescription);
    }

    @Transactional(readOnly = true)
    public List<PrescriptionResponse> getPrescriptionsByPatient(Long patientId) {
        List<Prescription> prescriptions = prescriptionRepository.findByPatientId(patientId);
        return prescriptions.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<PrescriptionResponse> getPrescriptionsByVisit(Long opdVisitId) {
        List<Prescription> prescriptions = prescriptionRepository.findByOpdVisitId(opdVisitId);
        return prescriptions.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private String generatePrescriptionNumber() {
        Long count = prescriptionRepository.countAll();
        return String.format("RX%06d", count + 1);
    }

    private PrescriptionResponse mapToResponse(Prescription prescription) {
        Patient patient = prescription.getPatient();
        Doctor doctor = prescription.getDoctor();

        Integer age = null;
        if (patient.getDateOfBirth() != null) {
            age = Period.between(patient.getDateOfBirth(), LocalDate.now()).getYears();
        }

        List<PrescriptionItemDto> itemDtos = prescription.getItems().stream()
                .map(item -> PrescriptionItemDto.builder()
                        .id(item.getId())
                        .medicineId(item.getMedicine().getId())
                        .medicineName(item.getMedicine().getMedicineName())
                        .genericName(item.getMedicine().getGenericName())
                        .dosage(item.getDosage())
                        .frequency(item.getFrequency())
                        .duration(item.getDuration())
                        .route(item.getRoute())
                        .instructions(item.getInstructions())
                        .quantity(item.getQuantity())
                        .build())
                .collect(Collectors.toList());

        return PrescriptionResponse.builder()
                .id(prescription.getId())
                .prescriptionNumber(prescription.getPrescriptionNumber())
                .opdVisitId(prescription.getOpdVisit() != null ? prescription.getOpdVisit().getId() : null)
                .patientId(patient.getId())
                .patientName(patient.getFirstName() + " " + patient.getLastName())
                .patientUhid(patient.getUhid())
                .patientAge(age)
                .patientGender(patient.getGender() != null ? patient.getGender().name() : null)
                .doctorId(doctor.getId())
                .doctorName(doctor.getUser().getFirstName() + " " + doctor.getUser().getLastName())
                .specialization(doctor.getSpecialization())
                .doctorQualification(doctor.getQualification())
                .prescriptionDate(prescription.getPrescriptionDate())
                .items(itemDtos)
                .specialInstructions(prescription.getSpecialInstructions())
                .validityDays(prescription.getValidityDays())
                .status(prescription.getStatus())
                .build();
    }
}