package com.hospital.hms.module.daycare.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DayCareDto {
    private Long id;
    private String dayCareNumber;
    private Long patientId;
    private String patientName;
    private String patientUhid;
    private Long doctorId;
    private String doctorName;
    private LocalDate admissionDate;
    private LocalDateTime admissionTime;
    private LocalDate dischargeDate;
    private LocalDateTime dischargeTime;
    private String procedureType;
    private String chiefComplaint;
    private String medicalHistory;
    private String drugHistory;
    private String onExamination;
    private String diagnosis;
    private String treatmentGiven;
    private String advice;
    private String prescription;
    private String dischargeSummary;
    private LocalDate followUpDate;
    private String status;
    private BigDecimal totalCharges;
    private String paymentStatus;
    private String admittedByName;
    private String dischargedByName;
    private String notes;
}
