package com.hospital.hms.module.billing.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BillResponse {

    private Long id;
    private String billNumber;
    private Long patientId;
    private String patientName;
    private String patientUhid;
    private Long appointmentId;
    private Long opdVisitId;
    private LocalDate billDate;
    private List<BillItemDto> items;
    private BigDecimal subtotal;
    private BigDecimal discountAmount;
    private BigDecimal discountPercentage;
    private BigDecimal taxAmount;
    private BigDecimal totalAmount;
    private BigDecimal paidAmount;
    private BigDecimal balanceAmount;
    private String status;
    private String paymentStatus;
    private Long generatedBy;
    private String generatedByName;
    private String notes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
