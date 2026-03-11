package com.hospital.hms.module.pharmacy.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProfitLossResponse {
    private LocalDate startDate;
    private LocalDate endDate;
    
    // Income
    private BigDecimal totalSalesIncome;
    private BigDecimal totalOtherIncome;
    private BigDecimal totalIncome;
    
    // Expenses
    private BigDecimal totalPurchaseExpense;
    private BigDecimal totalOperatingExpense;
    private BigDecimal totalExpense;
    
    // Profit/Loss
    private BigDecimal grossProfit;
    private BigDecimal netProfit;
    private BigDecimal profitMargin;
    
    // Category breakdown
    private Map<String, BigDecimal> incomeByCategory;
    private Map<String, BigDecimal> expenseByCategory;
    
    // Daily breakdown
    private List<DailyProfitLoss> dailyBreakdown;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DailyProfitLoss {
        private LocalDate date;
        private BigDecimal income;
        private BigDecimal expense;
        private BigDecimal profit;
    }
}
