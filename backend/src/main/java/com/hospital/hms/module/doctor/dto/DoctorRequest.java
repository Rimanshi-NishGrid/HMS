package com.hospital.hms.module.doctor.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DoctorRequest {

    @NotNull(message = "User ID is required")
    private Long userId;

    @NotBlank(message = "Specialization is required")
    private String specialization;

    private String qualification;

    @Min(value = 0, message = "Experience must be non-negative")
    private Integer experienceYears;

    @DecimalMin(value = "0.0", message = "Consultation fee must be non-negative")
    private BigDecimal consultationFee;

    private String registrationNumber;

    private Boolean isAvailable = true;

    @Min(value = 1, message = "Max appointments must be at least 1")
    @Max(value = 100, message = "Max appointments cannot exceed 100")
    private Integer maxAppointmentsPerDay = 20;
}
