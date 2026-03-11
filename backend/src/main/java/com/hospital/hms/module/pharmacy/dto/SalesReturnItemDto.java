package com.hospital.hms.module.pharmacy.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SalesReturnItemDto {

    @NotNull(message = "Original dispensing item ID is required")
    private Long originalDispensingItemId;

    @NotNull(message = "Medicine ID is required")
    private Long medicineId;

    @NotNull(message = "Batch ID is required")
    private Long batchId;

    @NotNull(message = "Original quantity is required")
    private Integer originalQuantity;

    @NotNull(message = "Return quantity is required")
    @Min(value = 1, message = "Return quantity must be at least 1")
    private Integer returnQuantity;

    @NotNull(message = "Unit price is required")
    private BigDecimal unitPrice;

    @NotNull(message = "Return amount is required")
    private BigDecimal returnAmount;

    private String returnReason;
}