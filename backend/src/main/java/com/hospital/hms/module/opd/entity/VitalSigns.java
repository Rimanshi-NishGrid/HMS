package com.hospital.hms.module.opd.entity;

import com.hospital.hms.common.entity.BaseEntity;
import com.hospital.hms.module.patient.entity.Patient;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "vital_signs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VitalSigns extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id", nullable = false)
    private Patient patient;

    @Column(name = "blood_pressure", length = 20)
    private String bloodPressure; // e.g., "120/80"

    @Column(name = "pulse_rate")
    private Integer pulseRate; // beats per minute

    @Column(name = "temperature", precision = 4, scale = 1)
    private BigDecimal temperature; // in Fahrenheit or Celsius

    @Column(name = "respiratory_rate")
    private Integer respiratoryRate; // breaths per minute

    @Column(name = "oxygen_saturation")
    private Integer oxygenSaturation; // SpO2 percentage

    @Column(name = "weight", precision = 5, scale = 2)
    private BigDecimal weight; // in kg

    @Column(name = "height", precision = 5, scale = 2)
    private BigDecimal height; // in cm

    @Column(name = "bmi", precision = 4, scale = 2)
    private BigDecimal bmi;

    @Column(name = "notes", length = 500)
    private String notes;
}