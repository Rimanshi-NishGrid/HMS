package com.hospital.hms.module.opd.entity;

import com.hospital.hms.common.entity.BaseEntity;
import com.hospital.hms.module.doctor.entity.Doctor;
import com.hospital.hms.module.patient.entity.Patient;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "prescriptions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Prescription extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id", nullable = false)
    private Patient patient;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "doctor_id", nullable = false)
    private Doctor doctor;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "opd_visit_id")
    private OpdVisit opdVisit;

    @Column(name = "prescription_date", nullable = false)
    private LocalDate prescriptionDate;

    @Column(name = "prescription_number", unique = true, length = 50)
    private String prescriptionNumber;

    @OneToMany(mappedBy = "prescription", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<PrescriptionItem> items = new ArrayList<>();

    @Column(name = "special_instructions", columnDefinition = "TEXT")
    private String specialInstructions;

    @Builder.Default
    @Column(name = "validity_days")
    private Integer validityDays = 30;

    @Column(name = "status", length = 20)
    private String status; // ACTIVE, DISPENSED, EXPIRED, CANCELLED

    // Helper method to add items
    public void addItem(PrescriptionItem item) {
        items.add(item);
        item.setPrescription(this);
    }
}