package com.hospital.hms.module.appointment.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AppointmentStatsResponse {
    private Long totalAppointments;
    private Long scheduledAppointments;
    private Long inProgressAppointments;
    private Long completedAppointments;
    private Long cancelledAppointments;
    
    // Payment method counts
    private Long cashPayments;
    private Long onlinePayments;
    private Long cardPayments;
    private Long insurancePayments;
}
