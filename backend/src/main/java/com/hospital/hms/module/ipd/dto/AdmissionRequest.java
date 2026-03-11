package com.hospital.hms.module.ipd.dto;

import jakarta.validation.constraints.NotNull;
import lombok.*;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdmissionRequest {
    @NotNull private Long patientId;
    @NotNull private Long doctorId;
    @NotNull private Long bedId;
    @NotNull private LocalDate admissionDate;
    private LocalDate expectedDischargeDate;
    @NotNull private String admissionType;
    @NotNull private String reasonForAdmission;
    private String diagnosis;
    private String notes;
}