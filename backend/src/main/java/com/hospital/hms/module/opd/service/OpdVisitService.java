package com.hospital.hms.module.opd.service;

import com.hospital.hms.module.appointment.entity.Appointment;
import com.hospital.hms.module.appointment.repository.AppointmentRepository;
import com.hospital.hms.module.doctor.entity.Doctor;
import com.hospital.hms.module.doctor.repository.DoctorRepository;
import com.hospital.hms.module.opd.dto.OpdVisitRequest;
import com.hospital.hms.module.opd.dto.OpdVisitResponse;
import com.hospital.hms.module.opd.dto.VitalSignsDto;
import com.hospital.hms.module.opd.entity.OpdVisit;
import com.hospital.hms.module.opd.entity.VitalSigns;
import com.hospital.hms.module.opd.repository.OpdVisitRepository;
import com.hospital.hms.module.patient.entity.Patient;
import com.hospital.hms.module.patient.repository.PatientRepository;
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
public class OpdVisitService {

    private final OpdVisitRepository opdVisitRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final AppointmentRepository appointmentRepository;

    @Transactional
    public OpdVisitResponse createVisit(OpdVisitRequest request) {
        log.info("Creating OPD visit for patient: {}", request.getPatientId());

        Patient patient = patientRepository.findById(request.getPatientId())
                .orElseThrow(() -> new RuntimeException("Patient not found"));

        Doctor doctor = doctorRepository.findById(request.getDoctorId())
                .orElseThrow(() -> new RuntimeException("Doctor not found"));

        // Create vital signs if provided
        VitalSigns vitalSigns = null;
        if (request.getVitalSigns() != null) {
            vitalSigns = mapToVitalSignsEntity(request.getVitalSigns(), patient);
        }

        // Get appointment if provided
        Appointment appointment = null;
        if (request.getAppointmentId() != null) {
            appointment = appointmentRepository.findById(request.getAppointmentId())
                    .orElse(null);

            if (appointment != null) {
                appointment.setStatus("IN_PROGRESS");
                appointmentRepository.save(appointment);
            }
        }

        OpdVisit opdVisit = OpdVisit.builder()
                .patient(patient)
                .doctor(doctor)
                .appointment(appointment)
                .vitalSigns(vitalSigns)
                .visitDate(request.getVisitDate())
                .chiefComplaint(request.getChiefComplaint())
                .historyOfPresentIllness(request.getHistoryOfPresentIllness())
                .examinationFindings(request.getExaminationFindings())
                .diagnosis(request.getDiagnosis())
                .treatmentPlan(request.getTreatmentPlan())
                .advice(request.getAdvice())
                .followUpDate(request.getFollowUpDate())
                .referredTo(request.getReferredTo())
                .visitType(request.getVisitType())
                .status("IN_PROGRESS")
                .build();

        OpdVisit saved = opdVisitRepository.save(opdVisit);
        log.info("OPD visit created: {}", saved.getId());

        return mapToResponse(saved);
    }

    @Transactional(readOnly = true)
    public OpdVisitResponse getVisitById(Long id) {
        OpdVisit visit = opdVisitRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("OPD visit not found"));
        return mapToResponse(visit);
    }
    @Transactional(readOnly = true)
    public List<OpdVisitResponse> getAllVisitsByHospital(Long hospitalId) {
        List<OpdVisit> visits = opdVisitRepository.findByPatient_Hospital_IdOrderByVisitDateDesc(hospitalId);
        return visits.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<OpdVisitResponse> getOpdQueue(Long hospitalId) {
        log.info("Fetching OPD queue for hospital: {}", hospitalId);

        // Get all OPD visits
        List<OpdVisit> visits = opdVisitRepository.findByPatient_Hospital_IdOrderByVisitDateDesc(hospitalId);
        List<OpdVisitResponse> visitResponses = visits.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());

        // Get scheduled appointments that haven't been converted to visits yet
        List<Appointment> scheduledAppointments = appointmentRepository
                .findByPatient_Hospital_IdAndStatusOrderByAppointmentDateDesc(hospitalId, "SCHEDULED");

        // Convert appointments to OpdVisitResponse format
        List<OpdVisitResponse> appointmentResponses = scheduledAppointments.stream()
                .map(this::mapAppointmentToResponse)
                .collect(Collectors.toList());

        // Combine both lists
        List<OpdVisitResponse> combined = new java.util.ArrayList<>(visitResponses);
        combined.addAll(appointmentResponses);

        // Sort by date (most recent first)
        combined.sort((a, b) -> {
            LocalDate dateA = a.getVisitDate();
            LocalDate dateB = b.getVisitDate();
            if (dateA == null && dateB == null) return 0;
            if (dateA == null) return 1;
            if (dateB == null) return -1;
            return dateB.compareTo(dateA);
        });

        log.info("OPD queue retrieved: {} visits, {} scheduled appointments",
                visitResponses.size(), appointmentResponses.size());

        return combined;
    }

    @Transactional
    public OpdVisitResponse createVisitFromAppointment(Long appointmentId) {
        log.info("Creating OPD visit from appointment: {}", appointmentId);

        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new RuntimeException("Appointment not found"));

        // Check if visit already exists for this appointment
        if (appointment.getStatus().equals("IN_PROGRESS") || appointment.getStatus().equals("COMPLETED")) {
            throw new RuntimeException("Visit already created for this appointment");
        }

        Patient patient = appointment.getPatient();
        Doctor doctor = appointment.getDoctor();

        // Create OPD visit from appointment
        OpdVisit opdVisit = OpdVisit.builder()
                .patient(patient)
                .doctor(doctor)
                .appointment(appointment)
                .visitDate(appointment.getAppointmentDate())
                .visitType("OPD")
                .status("IN_PROGRESS")
                .build();

        OpdVisit saved = opdVisitRepository.save(opdVisit);

        // Update appointment status
        appointment.setStatus("IN_PROGRESS");
        appointmentRepository.save(appointment);

        log.info("OPD visit created from appointment: {}", saved.getId());

        return mapToResponse(saved);
    }

    private OpdVisitResponse mapAppointmentToResponse(Appointment appointment) {
        Patient patient = appointment.getPatient();
        Doctor doctor = appointment.getDoctor();

        return OpdVisitResponse.builder()
                .appointmentId(appointment.getId())
                .patientId(patient.getId())
                .patientName(patient.getFirstName() + " " + patient.getLastName())
                .patientUhid(patient.getUhid())
                .doctorId(doctor.getId())
                .doctorName(doctor.getUser().getFirstName() + " " + doctor.getUser().getLastName())
                .specialization(doctor.getSpecialization())
                .visitDate(appointment.getAppointmentDate())
                .visitType(appointment.getAppointmentType())
                .status("SCHEDULED")
                .createdAt(appointment.getCreatedAt())
                .build();
    }




    @Transactional(readOnly = true)
    public List<OpdVisitResponse> getVisitsByPatient(Long patientId) {
        List<OpdVisit> visits = opdVisitRepository.findByPatientIdOrderByVisitDateDesc(patientId);
        return visits.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<OpdVisitResponse> getVisitsByDoctorAndDate(Long doctorId, LocalDate date) {
        List<OpdVisit> visits = opdVisitRepository.findByDoctorIdAndVisitDate(doctorId, date);
        return visits.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public OpdVisitResponse updateVisit(Long id, OpdVisitRequest request) {
        OpdVisit visit = opdVisitRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("OPD visit not found"));

        // Update vital signs
        if (request.getVitalSigns() != null) {
            if (visit.getVitalSigns() == null) {
                VitalSigns vitalSigns = mapToVitalSignsEntity(request.getVitalSigns(), visit.getPatient());
                visit.setVitalSigns(vitalSigns);
            } else {
                updateVitalSigns(visit.getVitalSigns(), request.getVitalSigns());
            }
        }

        visit.setChiefComplaint(request.getChiefComplaint());
        visit.setHistoryOfPresentIllness(request.getHistoryOfPresentIllness());
        visit.setExaminationFindings(request.getExaminationFindings());
        visit.setDiagnosis(request.getDiagnosis());
        visit.setTreatmentPlan(request.getTreatmentPlan());
        visit.setAdvice(request.getAdvice());
        visit.setFollowUpDate(request.getFollowUpDate());
        visit.setReferredTo(request.getReferredTo());

        OpdVisit updated = opdVisitRepository.save(visit);
        log.info("OPD visit updated: {}", updated.getId());

        return mapToResponse(updated);
    }

    @Transactional
    public void completeVisit(Long id) {
        OpdVisit visit = opdVisitRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("OPD visit not found"));

        visit.setStatus("COMPLETED");

        // Update appointment status if exists
        if (visit.getAppointment() != null) {
            visit.getAppointment().setStatus("COMPLETED");
            appointmentRepository.save(visit.getAppointment());
        }

        opdVisitRepository.save(visit);
        log.info("OPD visit completed: {}", id);
    }

    @Transactional
    public OpdVisitResponse updateVisitStatus(Long id, String status) {
        OpdVisit visit = opdVisitRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("OPD visit not found"));

        visit.setStatus(status);

        // Update appointment status if exists
        if (visit.getAppointment() != null) {
            visit.getAppointment().setStatus(status);
            appointmentRepository.save(visit.getAppointment());
        }

        OpdVisit updated = opdVisitRepository.save(visit);
        log.info("OPD visit status updated to {}: {}", status, id);

        return mapToResponse(updated);
    }

    private VitalSigns mapToVitalSignsEntity(VitalSignsDto dto, Patient patient) {
        return VitalSigns.builder()
                .patient(patient)
                .bloodPressure(dto.getBloodPressure())
                .pulseRate(dto.getPulseRate())
                .temperature(dto.getTemperature())
                .respiratoryRate(dto.getRespiratoryRate())
                .oxygenSaturation(dto.getOxygenSaturation())
                .weight(dto.getWeight())
                .height(dto.getHeight())
                .bmi(dto.getBmi())
                .notes(dto.getNotes())
                .build();
    }

    private void updateVitalSigns(VitalSigns entity, VitalSignsDto dto) {
        entity.setBloodPressure(dto.getBloodPressure());
        entity.setPulseRate(dto.getPulseRate());
        entity.setTemperature(dto.getTemperature());
        entity.setRespiratoryRate(dto.getRespiratoryRate());
        entity.setOxygenSaturation(dto.getOxygenSaturation());
        entity.setWeight(dto.getWeight());
        entity.setHeight(dto.getHeight());
        entity.setBmi(dto.getBmi());
        entity.setNotes(dto.getNotes());
    }

    private OpdVisitResponse mapToResponse(OpdVisit visit) {
        Patient patient = visit.getPatient();
        Doctor doctor = visit.getDoctor();

        VitalSignsDto vitalSignsDto = null;
        if (visit.getVitalSigns() != null) {
            VitalSigns vs = visit.getVitalSigns();
            vitalSignsDto = VitalSignsDto.builder()
                    .id(vs.getId())
                    .bloodPressure(vs.getBloodPressure())
                    .pulseRate(vs.getPulseRate())
                    .temperature(vs.getTemperature())
                    .respiratoryRate(vs.getRespiratoryRate())
                    .oxygenSaturation(vs.getOxygenSaturation())
                    .weight(vs.getWeight())
                    .height(vs.getHeight())
                    .bmi(vs.getBmi())
                    .notes(vs.getNotes())
                    .build();
        }

        return OpdVisitResponse.builder()
                .id(visit.getId())
                .appointmentId(visit.getAppointment() != null ? visit.getAppointment().getId() : null)
                .patientId(patient.getId())
                .patientName(patient.getFirstName() + " " + patient.getLastName())
                .patientUhid(patient.getUhid())
                .doctorId(doctor.getId())
                .doctorName(doctor.getUser().getFirstName() + " " + doctor.getUser().getLastName())
                .specialization(doctor.getSpecialization())
                .vitalSigns(vitalSignsDto)
                .visitDate(visit.getVisitDate())
                .chiefComplaint(visit.getChiefComplaint())
                .historyOfPresentIllness(visit.getHistoryOfPresentIllness())
                .examinationFindings(visit.getExaminationFindings())
                .diagnosis(visit.getDiagnosis())
                .treatmentPlan(visit.getTreatmentPlan())
                .advice(visit.getAdvice())
                .followUpDate(visit.getFollowUpDate())
                .referredTo(visit.getReferredTo())
                .visitType(visit.getVisitType())
                .status(visit.getStatus())
                .createdAt(visit.getCreatedAt())
                .build();
    }
}