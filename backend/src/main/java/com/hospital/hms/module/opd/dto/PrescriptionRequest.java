package com.hospital.hms.module.opd.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PrescriptionRequest {

    @NotNull(message = "Patient ID is required")
    private Long patientId;

    @NotNull(message = "Doctor ID is required")
    private Long doctorId;

    private Long opdVisitId;

    @NotNull(message = "Prescription date is required")
    private LocalDate prescriptionDate;

    @NotEmpty(message = "At least one medicine is required")
    private List<PrescriptionItemDto> items;

    private String specialInstructions;
    private Integer validityDays = 30;
}