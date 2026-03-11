package com.hospital.hms.module.appointment.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AppointmentRequest {

    @NotNull(message = "Patient ID is required")
    private Long patientId;

    @NotNull(message = "Doctor ID is required")
    private Long doctorId;

    @NotNull(message = "Appointment date is required")
    @FutureOrPresent(message = "Appointment date must be today or in the future")
    private LocalDate appointmentDate;

    @NotNull(message = "Appointment time is required")
    private LocalTime appointmentTime;

    @NotBlank(message = "Appointment type is required")
    private String appointmentType; // CONSULTATION, FOLLOW_UP, EMERGENCY

    private String paymentMethod; // CASH, CARD, UPI

    private Double discountAmount;

    private String notes;

    private String referredBy;

    private String patientCategory;

    private String transactionId;

    private String bankName;
}
