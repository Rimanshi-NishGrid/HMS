package com.hospital.hms.module.pharmacy.dto;

import jakarta.validation.constraints.*;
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
public class SalesReturnRequest {

    private Long dispensingId;
    private Long customerId;
    private String customerName;
    private String customerPhone;

    @NotNull(message = "Return date is required")
    private LocalDate returnDate;

    @NotBlank(message = "Return reason is required")
    private String reason;

    @NotEmpty(message = "At least one item must be returned")
    private List<SalesReturnItemRequest> items;

    private BigDecimal refundAmount = BigDecimal.ZERO;
    private String refundMode = "CASH";
    private String notes;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SalesReturnItemRequest {
        
        @NotNull(message = "Medicine ID is required")
        private Long medicineId;
        
        @NotBlank(message = "Batch number is required")
        private String batchNumber;
        
        @NotNull(message = "Return quantity is required")
        @Min(value = 1, message = "Return quantity must be at least 1")
        private Integer quantity;
        
        @NotNull(message = "Unit price is required")
        private BigDecimal price;
        
        private String reason;
    }
}