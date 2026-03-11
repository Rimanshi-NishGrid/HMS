package com.hospital.hms.module.pharmacy.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SalesInvoiceRequest {
    private String customerName;
    private String customerPhone;
    private Long patientId;
    private BigDecimal discountPercent;
    private String paymentMode; // CASH, CARD, UPI, CHEQUE, BANK_TRANSFER, CREDIT
    private String paymentStatus; // PAID, PENDING, PARTIAL
    private BigDecimal paidAmount;
    private List<SalesInvoiceItemRequest> items;
}
