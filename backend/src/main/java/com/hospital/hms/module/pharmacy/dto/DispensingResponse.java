package com.hospital.hms.module.pharmacy.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DispensingResponse {

    private Long id;
    private String dispensingNumber;
    private String billNumber;
    private String customerName;
    private String customerPhone;

    private Long patientId;
    private String patientName;
    private String patientUhid;

    private Long prescriptionId;
    private String prescriptionNumber;

    private LocalDate dispensingDate;
    private LocalDateTime dispensedAt;

    private String dispensedByName;
    private String paymentMode;

    private BigDecimal totalAmount;
    private BigDecimal discountAmount;
    private BigDecimal gstAmount;
    private BigDecimal netAmount;

    private String status;
    private String notes;

    private List<DispensingItemResponseDto> items;
}
