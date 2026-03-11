package com.hospital.hms.module.pharmacy.dto;

import lombok.Data;

@Data
public class StockTransferRequest {
    private Long medicineId;
    private String batchNumber;
    private Integer quantity;
    private String fromLocation; // BACKUP or COUNTER
    private String toLocation; // BACKUP or COUNTER
    private String reason;
    private String notes;
}
