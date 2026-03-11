package com.hospital.hms.module.opd.entity;

import com.hospital.hms.common.entity.BaseEntity;
import com.hospital.hms.module.appointment.entity.Appointment;
import com.hospital.hms.module.doctor.entity.Doctor;
import com.hospital.hms.module.patient.entity.Patient;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "opd_visits")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OpdVisit extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id", nullable = false)
    private Patient patient;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "doctor_id", nullable = false)
    private Doctor doctor;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "appointment_id")
    private Appointment appointment;

    @OneToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @JoinColumn(name = "vital_signs_id")
    private VitalSigns vitalSigns;

    @Column(name = "visit_date", nullable = false)
    private LocalDate visitDate;

    @Column(name = "chief_complaint", length = 1000)
    private String chiefComplaint;

    @Column(name = "history_of_present_illness", columnDefinition = "TEXT")
    private String historyOfPresentIllness;

    @Column(name = "drug_history", columnDefinition = "TEXT")
    private String drugHistory;

    @Column(name = "examination_findings", columnDefinition = "TEXT")
    private String examinationFindings;

    @Column(name = "diagnosis", columnDefinition = "TEXT")
    private String diagnosis;

    @Column(name = "treatment_plan", columnDefinition = "TEXT")
    private String treatmentPlan;

    @Column(name = "advice", columnDefinition = "TEXT")
    private String advice;

    @Column(name = "follow_up_date")
    private LocalDate followUpDate;

    @Column(name = "referred_to", length = 200)
    private String referredTo;

    @Column(name = "visit_type", length = 50)
    private String visitType; // NEW, FOLLOW_UP, EMERGENCY

    @Column(name = "status", length = 20)
    private String status; // IN_PROGRESS, COMPLETED, CANCELLED
}