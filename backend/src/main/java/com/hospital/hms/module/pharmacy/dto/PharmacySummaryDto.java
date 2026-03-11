package com.hospital.hms.module.pharmacy.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PharmacySummaryDto {

    private LocalDate date;

    // Stock
    private Long totalMedicines;
    private Long lowStockMedicines;
    private Long outOfStockMedicines;

    // Expiry
    private Long expiringSoonCount;  // Within 90 days
    private Long expiredCount;

    // Dispensing
    private Long totalDispensings;
    private BigDecimal totalRevenue;

    // Purchase Orders
    private Long pendingPOs;
    private Long approvedPOs;
}