package com.hospital.hms.module.pharmacy.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StockAdjustmentRequest {
    private Long medicineId;
    private String adjustmentType; // ADD, REMOVE, DAMAGE, EXPIRED, CORRECTION
    private Integer quantity;
    private String reason;
    private String batchNumber;
    private String stockLocation; // COUNTER, BACKUP
    private String notes;
}
