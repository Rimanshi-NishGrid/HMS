package com.hospital.hms.module.daycare.dto;

import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DayCareRequest {
    @NotNull(message = "Patient ID is required")
    private Long patientId;

    @NotNull(message = "Doctor ID is required")
    private Long doctorId;

    private String procedureType;
    private String chiefComplaint;
    private BigDecimal totalCharges;
    private String notes;
}
