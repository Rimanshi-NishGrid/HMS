package com.hospital.hms.module.billing.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentResponse {

    private Long id;
    private String paymentNumber;
    private Long billId;
    private String billNumber;
    private LocalDate paymentDate;
    private BigDecimal amount;
    private String paymentMode;
    private String transactionId;
    private String referenceNumber;
    private String status;
    private Long receivedBy;
    private String receivedByName;
    private String notes;
    private LocalDateTime createdAt;
}
