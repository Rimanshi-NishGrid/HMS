package com.hospital.hms.module.opd.entity;

import com.hospital.hms.common.entity.BaseEntity;
import com.hospital.hms.module.pharmacy.entity.Medicine;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "prescription_items")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PrescriptionItem extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "prescription_id", nullable = false)
    private Prescription prescription;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "medicine_id", nullable = false)
    private Medicine medicine;

    @Column(name = "dosage", length = 100)
    private String dosage; // e.g., "1 tablet", "5ml"

    @Column(name = "frequency", length = 100)
    private String frequency; // e.g., "Twice daily", "After meals"

    @Column(name = "duration", length = 100)
    private String duration; // e.g., "7 days", "2 weeks"

    @Column(name = "route", length = 50)
    private String route; // ORAL, INJECTION, TOPICAL, etc.

    @Column(name = "instructions", length = 500)
    private String instructions; // Special instructions

    @Column(name = "quantity")
    private Integer quantity; // Total quantity to dispense
}