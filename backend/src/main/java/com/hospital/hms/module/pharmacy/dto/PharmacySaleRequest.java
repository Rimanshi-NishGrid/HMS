package com.hospital.hms.module.pharmacy.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class PharmacySaleRequest {
    private Long patientId;
    private String patientCategory; // OPD, IPD, DAY_CARE, EMERGENCY, NON_REGISTERED
    private String patientName; // For non-registered
    private String patientContact; // For non-registered
    private BigDecimal discountAmount;
    private String paymentMode; // CASH, CARD, UPI, IPD_BILLING
    private String notes;
    private List<PharmacySaleItemRequest> items;
}
