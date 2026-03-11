package com.hospital.hms.module.pharmacy.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SalesInvoiceItemRequest {
    private Long medicineId;
    private String batchNumber;
    private String barcode;
    private Integer quantity;
    private BigDecimal mrp;
    private BigDecimal sellingPrice;
    private BigDecimal discountPercent;
    private BigDecimal gstPercent;
}
