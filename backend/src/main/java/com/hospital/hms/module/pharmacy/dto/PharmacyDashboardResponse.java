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
public class PharmacyDashboardResponse {
    private BigDecimal todaySales;
    private BigDecimal todayPurchases;
    private Long totalStock;
    private Long lowStockAlerts;
    private Long expiryAlerts;
    private BigDecimal totalProfit;
    private BigDecimal todayCreditSales; // Paid sales only
    private Long totalMedicines;
    private Long todaySalesCount;
    private Long todayPurchasesCount;
}
