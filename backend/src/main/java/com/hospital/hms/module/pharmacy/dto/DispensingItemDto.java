package com.hospital.hms.module.pharmacy.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DispensingItemDto {

    @NotNull(message = "Medicine ID is required")
    private Long medicineId;

    @NotNull(message = "Batch ID is required")
    private Long batchId;

    @NotNull(message = "Quantity is required")
    @Min(value = 1, message = "Quantity must be at least 1")
    private Integer quantityDispensed;

    private String dosageInstructions;
    
    private BigDecimal mrp = BigDecimal.ZERO;
    
    private BigDecimal sellPrice = BigDecimal.ZERO;
    
    private BigDecimal discount = BigDecimal.ZERO;
    
    private BigDecimal gstPercentage = BigDecimal.ZERO;
    
    private BigDecimal gstAmount = BigDecimal.ZERO;
    
    private BigDecimal totalAmount = BigDecimal.ZERO;
}
