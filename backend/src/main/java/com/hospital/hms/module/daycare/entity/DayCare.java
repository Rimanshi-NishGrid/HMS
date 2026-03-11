package com.hospital.hms.module.daycare.entity;

import com.hospital.hms.module.auth.entity.User;
import com.hospital.hms.module.doctor.entity.Doctor;
import com.hospital.hms.module.patient.entity.Patient;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "day_care", schema = "hms")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DayCare {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "day_care_number", unique = true, nullable = false)
    private String dayCareNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id", nullable = false)
    private Patient patient;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "doctor_id", nullable = false)
    private Doctor doctor;

    @Column(name = "admission_date", nullable = false)
    private LocalDate admissionDate;

    @Column(name = "admission_time", nullable = false)
    private LocalDateTime admissionTime;

    @Column(name = "discharge_date")
    private LocalDate dischargeDate;

    @Column(name = "discharge_time")
    private LocalDateTime dischargeTime;

    @Column(name = "procedure_type")
    private String procedureType;

    @Column(name = "chief_complaint", columnDefinition = "TEXT")
    private String chiefComplaint;

    @Column(name = "medical_history", columnDefinition = "TEXT")
    private String medicalHistory;

    @Column(name = "drug_history", columnDefinition = "TEXT")
    private String drugHistory;

    @Column(name = "on_examination", columnDefinition = "TEXT")
    private String onExamination;

    @Column(name = "diagnosis", columnDefinition = "TEXT")
    private String diagnosis;

    @Column(name = "treatment_given", columnDefinition = "TEXT")
    private String treatmentGiven;

    @Column(name = "advice", columnDefinition = "TEXT")
    private String advice;

    @Column(name = "prescription", columnDefinition = "TEXT")
    private String prescription;

    @Column(name = "discharge_summary", columnDefinition = "TEXT")
    private String dischargeSummary;

    @Column(name = "follow_up_date")
    private LocalDate followUpDate;

    @Column(name = "status", nullable = false)
    private String status;

    @Column(name = "total_charges", precision = 10, scale = 2)
    private BigDecimal totalCharges;

    @Column(name = "payment_status")
    private String paymentStatus;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "admitted_by")
    private User admittedBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "discharged_by")
    private User dischargedBy;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;
}
