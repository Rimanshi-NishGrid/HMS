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
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerReturnResponse {
    
    private Long id;
    private String returnNumber;
    private String billNumber;
    private String prescriptionNumber;
    private String customerName;
    private String customerPhone;
    private LocalDate purchaseDate;
    private LocalDate returnDate;
    private BigDecimal refundAmount;
    private String refundMode;
    private String returnReason;
    private String notes;
    private String status;
    private String processedByName;
    private LocalDateTime createdAt;
    private List<CustomerReturnItemResponse> items;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CustomerReturnItemResponse {
        private Long id;
        private String medicineName;
        private Integer quantity;
        private BigDecimal price;
        private BigDecimal discount;
        private BigDecimal gstPercentage;
        private BigDecimal gstAmount;
        private BigDecimal totalAmount;
    }
}