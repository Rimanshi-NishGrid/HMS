package com.hospital.hms.module.pharmacy.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PurchaseReturnResponse {

    private Long id;
    private String returnNumber;
    private Long vendorId;
    private String vendorName;
    private LocalDate returnDate;
    private LocalDateTime returnedAt;
    private String processedByName;
    private String returnReason;
    private BigDecimal totalReturnAmount;
    private BigDecimal creditNoteAmount;
    private String status;
    private String notes;
    private List<PurchaseReturnItemResponseDto> items;
}

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
class PurchaseReturnItemResponseDto {
    private Long id;
    private String medicineName;
    private String batchNumber;
    private Integer returnQuantity;
    private BigDecimal unitPrice;
    private BigDecimal returnAmount;
    private String returnReason;
}