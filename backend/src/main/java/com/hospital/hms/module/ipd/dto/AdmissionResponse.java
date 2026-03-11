package com.hospital.hms.module.ipd.dto;

import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdmissionResponse {
    private Long id;
    private String admissionNumber;
    private Long patientId;
    private String patientName;
    private String patientUhid;
    private Long doctorId;
    private String doctorName;
    private Long bedId;
    private String bedNumber;
    private String wardName;
    private LocalDate admissionDate;
    private LocalDateTime admissionTime;
    private LocalDate expectedDischargeDate;
    private LocalDate actualDischargeDate;
    private String admissionType;
    private String reasonForAdmission;
    private String diagnosis;
    private String status;
    private String dischargeSummary;
    private String dischargeInstructions;
    private String notes;
}