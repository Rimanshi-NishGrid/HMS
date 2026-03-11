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
public class CustomerReturnRequest {
    
    private String billNumber;
    private String prescriptionNumber;
    
    @NotBlank(message = "Customer name is required")
    private String customerName;
    
    private String customerPhone;
    
    @NotNull(message = "Purchase date is required")
    private LocalDate purchaseDate;
    
    @NotNull(message = "Return date is required")
    private LocalDate returnDate;
    
    @NotNull(message = "Refund amount is required")
    private BigDecimal refundAmount;
    
    @Builder.Default
    private String refundMode = "CASH";
    
    @NotBlank(message = "Return reason is required")
    private String reason;
    
    private String notes;
    
    @NotEmpty(message = "At least one item must be returned")
    private List<CustomerReturnItemRequest> items;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CustomerReturnItemRequest {
        
        @NotNull(message = "Medicine ID is required")
        private Long medicineId;
        
        @NotNull(message = "Quantity is required")
        @Min(value = 1, message = "Quantity must be at least 1")
        private Integer quantity;
        
        @NotNull(message = "Sell price is required")
        private BigDecimal price;
        
        private BigDecimal discount;
        private BigDecimal gstPercentage;
        private BigDecimal totalAmount;
    }
}