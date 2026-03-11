package com.hospital.hms.module.ipd.dto;

import lombok.*;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NursingNoteDto {
    private Long id;
    private Long admissionId;
    private LocalDateTime noteDateTime;
    private String vitalSigns;
    private String observations;
    private String careProvided;
    private String medicationsAdministered;
    private String intakeOutput;
    private String recordedByName;
    private String notes;
}