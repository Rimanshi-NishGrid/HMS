package com.hospital.hms.module.lab.dto;

import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LabResultResponse {

    private Long id;
    private Long labOrderItemId;
    private String orderNumber;
    private String testName;
    private String testCode;
    private Long patientId;
    private String patientName;
    private String patientUhid;
    private LocalDateTime resultDate;
    private String status;
    private String interpretation;
    private String remarks;
    private Long performedBy;
    private String performedByName;
    private Long verifiedBy;
    private String verifiedByName;
    private LocalDateTime verifiedAt;
    private List<ParameterDto> parameters;
    private LocalDateTime createdAt;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ParameterDto {
        private Long id;
        private String parameterName;
        private String parameterValue;
        private String unit;
        private String normalRange;
        private Boolean isAbnormal;
        private Boolean isCritical;
        private String criticalLow;
        private String criticalHigh;
        private String remarks;
    }
}
