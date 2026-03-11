package com.hospital.hms.module.pharmacy.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StockAlertDto {

    private String alertType;  // LOW_STOCK, OUT_OF_STOCK, EXPIRING_SOON, EXPIRED
    private Long medicineId;
    private String medicineName;
    private String medicineCode;

    // For stock alerts
    private Integer currentStock;
    private Integer minimumLevel;
    private Integer reorderLevel;

    // For expiry alerts
    private String batchNumber;
    private LocalDate expiryDate;
    private Integer quantityInBatch;
    private Integer daysUntilExpiry;
}