package com.hospital.hms.module.pharmacy.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SupplierPaymentRequest {
    private Long vendorId;
    private Long purchaseInvoiceId; // Optional - can be null for general payment
    private LocalDate paymentDate;
    private BigDecimal amount;
    private String paymentMode; // CASH, CARD, UPI, CHEQUE, BANK_TRANSFER
    private String referenceNumber;
    private String notes;
}
