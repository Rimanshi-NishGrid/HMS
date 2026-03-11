package com.hospital.hms.module.billing.dto;

import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentRequest {

    @NotNull(message = "Bill ID is required")
    private Long billId;

    @NotNull(message = "Payment date is required")
    private LocalDate paymentDate;

    @NotNull(message = "Amount is required")
    private BigDecimal amount;

    @NotNull(message = "Payment mode is required")
    private String paymentMode;  // CASH, CARD, UPI, NETBANKING, CHEQUE, INSURANCE

    private String transactionId;

    private String referenceNumber;

    @NotNull(message = "Received by user ID is required")
    private Long receivedBy;

    private String notes;
}
