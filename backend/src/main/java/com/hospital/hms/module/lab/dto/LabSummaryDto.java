package com.hospital.hms.module.lab.dto;

import lombok.*;

import java.time.LocalDate;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LabSummaryDto {

    private LocalDate date;

    // Orders
    private Long totalOrders;
    private Long pendingOrders;
    private Long inProgressOrders;
    private Long completedOrders;

    // Tests
    private Long totalTests;
    private Long pendingTests;
    private Long completedTests;

    // Results
    private Long totalResults;
    private Long verifiedResults;
    private Long pendingVerification;

    // Category breakdown
    private Map<String, Long> ordersByCategory;
}
