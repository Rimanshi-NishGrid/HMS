package com.hospital.hms.module.ipd.entity;

import com.hospital.hms.common.entity.BaseEntity;
import com.hospital.hms.module.auth.entity.User;
import com.hospital.hms.module.doctor.entity.Doctor;
import com.hospital.hms.module.patient.entity.Patient;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "admissions", schema = "hms")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Admission extends BaseEntity {

    @Column(name = "admission_number", unique = true, nullable = false, length = 50)
    private String admissionNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id", nullable = false)
    private Patient patient;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "doctor_id", nullable = false)
    private Doctor doctor;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bed_id", nullable = false)
    private Bed bed;

    @Column(name = "admission_date", nullable = false)
    private LocalDate admissionDate;

    @Column(name = "admission_time")
    private LocalDateTime admissionTime;

    @Column(name = "expected_discharge_date")
    private LocalDate expectedDischargeDate;

    @Column(name = "actual_discharge_date")
    private LocalDate actualDischargeDate;

    @Column(name = "discharge_time")
    private LocalDateTime dischargeTime;

    @Column(name = "admission_type", nullable = false)
    private String admissionType; // EMERGENCY, PLANNED, REFERRAL

    @Column(name = "reason_for_admission", columnDefinition = "TEXT", nullable = false)
    private String reasonForAdmission;

    @Column(name = "diagnosis", columnDefinition = "TEXT")
    private String diagnosis;

    @Column(name = "status", nullable = false)
    @Builder.Default
    private String status = "ADMITTED"; // ADMITTED, DISCHARGED, TRANSFERRED

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "admitted_by")
    private User admittedBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "discharged_by")
    private User dischargedBy;

    @Column(name = "discharge_summary", columnDefinition = "TEXT")
    private String dischargeSummary;

    @Column(name = "discharge_instructions", columnDefinition = "TEXT")
    private String dischargeInstructions;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Builder.Default
    @OneToMany(mappedBy = "admission", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<NursingNote> nursingNotes = new ArrayList<>();
}