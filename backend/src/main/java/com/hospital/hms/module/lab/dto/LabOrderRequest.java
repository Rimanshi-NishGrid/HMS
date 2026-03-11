package com.hospital.hms.module.lab.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LabOrderRequest {

    @NotNull(message = "Patient ID is required")
    private Long patientId;

    @NotNull(message = "Ordered by (Doctor ID) is required")
    private Long orderedBy;

    private Long appointmentId;

    private Long opdVisitId;

    @NotNull(message = "Order date is required")
    private LocalDate orderDate;

    @NotEmpty(message = "At least one test must be ordered")
    private List<Long> testTemplateIds;

    private Boolean isUrgent = false;

    private String clinicalNotes;

    private String notes;
}