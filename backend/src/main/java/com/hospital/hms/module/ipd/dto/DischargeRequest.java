package com.hospital.hms.module.ipd.dto;

import jakarta.validation.constraints.NotNull;
import lombok.*;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DischargeRequest {
    @NotNull private LocalDate dischargeDate;
    @NotNull private String dischargeSummary;
    private String dischargeInstructions;
    private String notes;
}