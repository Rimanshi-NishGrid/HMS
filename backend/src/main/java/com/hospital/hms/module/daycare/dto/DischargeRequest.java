package com.hospital.hms.module.daycare.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DischargeRequest {
    private String dischargeSummary;
    private LocalDate followUpDate;
    private String notes;
    private String paymentStatus;
    private BigDecimal totalCharges;
}
