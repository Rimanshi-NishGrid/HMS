package com.hospital.hms.module.ipd.dto;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IPDBillDto {
    private Long id;
    private String billNumber;
    private Long admissionId;
    private String admissionNumber;
    private Long patientId;
    private String patientName;
    private LocalDate billDate;
    private LocalDate fromDate;
    private LocalDate toDate;
    private BigDecimal subtotal;
    private BigDecimal discountAmount;
    private BigDecimal taxAmount;
    private BigDecimal totalAmount;
    private BigDecimal paidAmount;
    private BigDecimal balanceAmount;
    private String status;
    private List<IPDBillingItemDto> items;
}