package com.hospital.hms.module.opd.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PrescriptionResponse {

    private Long id;
    private String prescriptionNumber;
    private Long opdVisitId;
    private Long patientId;
    private String patientName;
    private String patientUhid;
    private Integer patientAge;
    private String patientGender;
    private Long doctorId;
    private String doctorName;
    private String specialization;
    private String doctorQualification;
    private LocalDate prescriptionDate;
    private List<PrescriptionItemDto> items;
    private String specialInstructions;
    private Integer validityDays;
    private String status;
}