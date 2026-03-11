package com.hospital.hms.module.lab.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LabResultRequest {

    @NotNull(message = "Lab order item ID is required")
    private Long labOrderItemId;

    @NotNull(message = "Result date is required")
    private LocalDateTime resultDate;

    private String interpretation;

    private String remarks;

    @NotNull(message = "Performed by user ID is required")
    private Long performedBy;

    @NotEmpty(message = "At least one parameter is required")
    @Valid
    private List<ParameterDto> parameters;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ParameterDto {
        @NotNull(message = "Parameter name is required")
        private String parameterName;

        private String parameterValue;

        private String unit;

        private String normalRange;

        private Boolean isAbnormal;

        private String criticalLow;

        private String criticalHigh;

        private String remarks;
    }
}
