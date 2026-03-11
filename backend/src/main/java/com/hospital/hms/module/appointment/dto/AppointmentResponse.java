package com.hospital.hms.module.appointment.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AppointmentResponse {

    private Long id;
    private Long patientId;
    private String patientUhid;
    private String patientName;
    private String patientPhone;
    private String patientAddress;
    private String patientGender;
    private Integer patientAge;
    private Long doctorId;
    private String doctorName;
    private String specialization;
    private LocalDate appointmentDate;
    private LocalTime appointmentTime;
    private String status;
    private String appointmentType;
    private BigDecimal consultationFee;
    private String paymentStatus;
    private String paymentMethod;
    private BigDecimal discountAmount;
    private String notes;
    private String cancelledReason;
    private String consultationNumber;
    private String billNumber;
    private String referredBy;
    private String patientCategory;
    private String transactionId;
    private String bankName;
    private String hospitalName;
    private String hospitalAddress;
    private String hospitalCity;
    private String hospitalState;
    private String hospitalPincode;
    private String hospitalContactNumber;
}
