package com.hospital.hms.module.pharmacy.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DispensingItemResponseDto {
    private Long id;
    private String medicineName;
    private String batchNumber;
    private Integer quantityDispensed;
    private BigDecimal unitPrice;
    private BigDecimal mrp;
    private BigDecimal sellPrice;
    private BigDecimal discount;
    private BigDecimal gstPercentage;
    private BigDecimal gstAmount;
    private BigDecimal totalPrice;
    private String dosageInstructions;
}
