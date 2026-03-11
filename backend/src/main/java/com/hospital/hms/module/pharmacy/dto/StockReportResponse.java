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
public class StockReportResponse {
    private Integer totalMedicines;
    private Integer lowStockCount;
    private Integer outOfStockCount;
    private BigDecimal totalStockValue;
    private List<StockItem> stockItems;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StockItem {
        private Long medicineId;
        private String medicineCode;
        private String medicineName;
        private String category;
        private Integer counterStock;
        private Integer backupStock;
        private Integer totalStock;
        private Integer reorderLevel;
        private BigDecimal purchasePrice;
        private BigDecimal sellPrice;
        private BigDecimal stockValue;
        private String status; // IN_STOCK, LOW_STOCK, OUT_OF_STOCK
    }
}
