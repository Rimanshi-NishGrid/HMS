package com.hospital.hms.module.pharmacy.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class PharmacySaleItemRequest {
    private Long medicineId;
    private String batchNumber;
    private Integer quantity;
    private BigDecimal unitPrice;
    private BigDecimal discountPercent;
    private BigDecimal taxPercent;
}
