package com.hospital.hms.module.appointment.entity;

import com.hospital.hms.common.entity.BaseEntity;
import com.hospital.hms.module.doctor.entity.Doctor;
import com.hospital.hms.module.patient.entity.Patient;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "appointments")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Appointment extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id", nullable = false)
    private Patient patient;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "doctor_id", nullable = false)
    private Doctor doctor;

    @Column(name = "appointment_date", nullable = false)
    private LocalDate appointmentDate;

    @Column(name = "appointment_time", nullable = false)
    private LocalTime appointmentTime;

    @Column(name = "status", length = 20)
    private String status; // SCHEDULED, CONFIRMED, IN_PROGRESS, COMPLETED, CANCELLED, NO_SHOW

    @Column(name = "appointment_type", length = 50)
    private String appointmentType; // CONSULTATION, FOLLOW_UP, EMERGENCY

    @Column(name = "consultation_fee", precision = 10, scale = 2)
    private BigDecimal consultationFee;

    @Column(name = "payment_status", length = 20)
    private String paymentStatus; // PENDING, PAID, REFUNDED

    @Column(name = "payment_method", length = 20)
    private String paymentMethod; // CASH, CARD, UPI

    @Column(name = "discount_amount", precision = 10, scale = 2)
    private BigDecimal discountAmount;

    @Column(name = "notes", length = 1000)
    private String notes;

    @Column(name = "cancelled_reason", length = 500)
    private String cancelledReason;

    @Column(name = "consultation_number", unique = true, length = 50)
    private String consultationNumber;

    @Column(name = "bill_number", unique = true, length = 50)
    private String billNumber;

    @Column(name = "referred_by", length = 200)
    private String referredBy;

    @Column(name = "patient_category", length = 100)
    private String patientCategory;

    @Column(name = "transaction_id", length = 100)
    private String transactionId;

    @Column(name = "bank_name", length = 100)
    private String bankName;
}
