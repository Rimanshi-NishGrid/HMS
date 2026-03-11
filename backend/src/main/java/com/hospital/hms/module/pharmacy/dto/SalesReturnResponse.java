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
public class SalesReturnResponse {

    private Long id;
    private String returnNumber;
    private Long originalDispensingId;
    private String originalBillNumber;
    private String customerName;
    private String customerPhone;
    private LocalDate returnDate;
    private LocalDateTime returnedAt;
    private String processedByName;
    private String returnReason;
    private BigDecimal totalReturnAmount;
    private BigDecimal refundAmount;
    private String refundMode;
    private String status;
    private String notes;
    private List<SalesReturnItemResponseDto> items;
}

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
class SalesReturnItemResponseDto {
    private Long id;
    private String medicineName;
    private String batchNumber;
    private Integer originalQuantity;
    private Integer returnQuantity;
    private BigDecimal unitPrice;
    private BigDecimal returnAmount;
    private String returnReason;
}