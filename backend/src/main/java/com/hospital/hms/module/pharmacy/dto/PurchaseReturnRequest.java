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
public class PurchaseReturnRequest {
    
    @NotNull(message = "Vendor ID is required")
    private Long vendorId;
    
    @NotNull(message = "Return date is required")
    private LocalDate returnDate;
    
    @NotBlank(message = "Return reason is required")
    private String reason;
    
    @NotEmpty(message = "At least one item must be returned")
    private List<PurchaseReturnItemRequest> items;
    
    private BigDecimal creditNoteAmount = BigDecimal.ZERO;
    private String notes;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PurchaseReturnItemRequest {
        
        @NotNull(message = "Medicine ID is required")
        private Long medicineId;
        
        @NotNull(message = "Batch ID is required")
        private Long batchId;
        
        @NotNull(message = "Return quantity is required")
        @Min(value = 1, message = "Return quantity must be at least 1")
        private Integer quantity;
        
        @NotNull(message = "Unit price is required")
        private BigDecimal price;
        
        private String reason;
    }
}
