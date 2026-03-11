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
public class ExpiryReportResponse {
    private Integer expiredCount;
    private Integer criticalCount; // < 30 days
    private Integer warningCount; // 30-90 days
    private BigDecimal expiredValue;
    private List<ExpiryItem> expiryItems;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ExpiryItem {
        private Long medicineId;
        private String medicineName;
        private String medicineCode;
        private String batchNumber;
        private LocalDate expiryDate;
        private Integer quantity;
        private String location; // COUNTER, BACKUP
        private Integer daysToExpiry;
        private String status; // EXPIRED, CRITICAL, WARNING, NORMAL
        private BigDecimal value;
    }
}
