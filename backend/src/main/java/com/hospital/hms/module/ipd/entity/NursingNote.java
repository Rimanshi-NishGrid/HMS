package com.hospital.hms.module.ipd.entity;

import com.hospital.hms.common.entity.BaseEntity;
import com.hospital.hms.module.auth.entity.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "nursing_notes", schema = "hms")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NursingNote extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "admission_id", nullable = false)
    private Admission admission;

    @Column(name = "note_date_time", nullable = false)
    private LocalDateTime noteDateTime;

    @Column(name = "vital_signs", columnDefinition = "TEXT")
    private String vitalSigns; // JSON format: {"bp": "120/80", "pulse": "72", "temp": "98.6"}

    @Column(name = "observations", columnDefinition = "TEXT")
    private String observations;

    @Column(name = "care_provided", columnDefinition = "TEXT")
    private String careProvided;

    @Column(name = "medications_administered", columnDefinition = "TEXT")
    private String medicationsAdministered;

    @Column(name = "intake_output", columnDefinition = "TEXT")
    private String intakeOutput; // Fluid intake and output

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "recorded_by", nullable = false)
    private User recordedBy;

    @Column(columnDefinition = "TEXT")
    private String notes;
}