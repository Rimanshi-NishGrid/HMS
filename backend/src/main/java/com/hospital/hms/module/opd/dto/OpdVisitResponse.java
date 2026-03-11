package com.hospital.hms.module.opd.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OpdVisitResponse {
    private Long id;
    private Long appointmentId; // Reference to appointment if this is from an appointment
    private Long patientId;
    private String patientName;
    private String patientUhid;
    private Long doctorId;
    private String doctorName;
    private String specialization;
    private VitalSignsDto vitalSigns;
    private LocalDate visitDate;
    private String chiefComplaint;
    private String historyOfPresentIllness;
    private String examinationFindings;
    private String diagnosis;
    private String treatmentPlan;
    private String advice;
    private LocalDate followUpDate;
    private String referredTo;
    private String visitType;
    private String status;
    private LocalDateTime createdAt;
}