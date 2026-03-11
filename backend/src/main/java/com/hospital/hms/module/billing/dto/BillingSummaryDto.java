package com.hospital.hms.module.billing.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BillingSummaryDto {

    private LocalDate date;

    // Bills
    private Long totalBills;
    private BigDecimal totalRevenue;
    private BigDecimal totalOutstanding;

    // Payments
    private Long totalPayments;
    private BigDecimal totalCollection;

    // Payment mode breakdown
    private Map<String, BigDecimal> collectionByMode;

    // Status breakdown
    private Long unpaidBills;
    private Long partialBills;
    private Long paidBills;
}