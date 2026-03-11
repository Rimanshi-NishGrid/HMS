package com.hospital.hms.module.pharmacy.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
public class VendorBillingRequest {
    private Long vendorId;
    private LocalDate billDate;
    private LocalDate dueDate;
    private BigDecimal discountAmount;
    private BigDecimal taxAmount;
    private String paymentMode;
    private String notes;
    private List<VendorBillingItemRequest> items;
}
