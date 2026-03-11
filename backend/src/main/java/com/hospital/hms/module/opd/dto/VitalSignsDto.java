package com.hospital.hms.module.opd.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VitalSignsDto {
    private Long id;
    private String bloodPressure;
    private Integer pulseRate;
    private BigDecimal temperature;
    private Integer respiratoryRate;
    private Integer oxygenSaturation;
    private BigDecimal weight;
    private BigDecimal height;
    private BigDecimal bmi;
    private String notes;
}