package com.hospital.hms.module.lab.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LabTestTemplateDto {

    private Long id;

    @NotBlank(message = "Test code is required")
    private String testCode;

    @NotBlank(message = "Test name is required")
    private String testName;

    @NotBlank(message = "Test category is required")
    private String testCategory;

    private String description;

    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.0", message = "Price must be non-negative")
    private BigDecimal price;

    @Min(value = 1, message = "Turnaround time must be at least 1 hour")
    private Integer turnaroundTimeHours;

    private String sampleType;

    private String preparationInstructions;

    @Builder.Default
    private Boolean isActive = true;

    private List<String> parameters;
}