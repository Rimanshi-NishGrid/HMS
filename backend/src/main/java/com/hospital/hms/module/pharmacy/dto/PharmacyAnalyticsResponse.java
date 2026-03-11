package com.hospital.hms.module.pharmacy.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PharmacyAnalyticsResponse {
    private Long totalSales;
    private BigDecimal totalRevenue;
    private BigDecimal totalProfit;
    private BigDecimal totalLoss;
    private List<MedicineAnalytics> topSellingMedicines;
    private List<MedicineAnalytics> leastSellingMedicines;
    private List<DailySalesRecord> dailySalesRecords;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MedicineAnalytics {
        private Long medicineId;
        private String medicineName;
        private Long quantitySold;
        private BigDecimal revenue;
        private BigDecimal profit;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DailySalesRecord {
        private String date;
        private Long salesCount;
        private BigDecimal revenue;
        private BigDecimal profit;
    }
}
