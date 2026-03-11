package com.hospital.hms.module.pharmacy.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StockTransactionRequest {

    @NotNull(message = "Medicine ID is required")
    private Long medicineId;

    private Long batchId;

    @NotBlank(message = "Transaction type is required")
    private String transactionType;  // IN, OUT

    @NotBlank(message = "Transaction category is required")
    private String transactionCategory;  // PURCHASE, DISPENSING, RETURN, ADJUSTMENT, WASTAGE, EXPIRED

    @NotNull(message = "Quantity is required")
    @Min(value = 1, message = "Quantity must be at least 1")
    private Integer quantity;

    private BigDecimal unitPrice;

    @NotNull(message = "Transaction date is required")
    private LocalDateTime transactionDate;

    private String referenceType;

    private Long referenceId;

    private String remarks;
}