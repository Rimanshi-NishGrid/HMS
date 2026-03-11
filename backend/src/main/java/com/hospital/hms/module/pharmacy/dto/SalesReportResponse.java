package com.hospital.hms.module.pharmacy.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SalesReportResponse {
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer totalBills;
    private BigDecimal totalAmount;
    private BigDecimal totalDiscount;
    private BigDecimal totalGst;
    private BigDecimal netAmount;
    private List<DailySales> dailySales;
    private List<TopMedicine> topMedicines;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DailySales {
        private LocalDate date;
        private Integer billCount;
        private BigDecimal amount;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TopMedicine {
        private String medicineName;
        private Integer quantitySold;
        private BigDecimal revenue;
    }
}
