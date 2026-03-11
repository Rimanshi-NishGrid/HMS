package com.hospital.hms.module.opd.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OpdVisitRequest {

    @NotNull(message = "Patient ID is required")
    private Long patientId;

    @NotNull(message = "Doctor ID is required")
    private Long doctorId;

    private Long appointmentId;

    private VitalSignsDto vitalSigns;

    @NotNull(message = "Visit date is required")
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
}