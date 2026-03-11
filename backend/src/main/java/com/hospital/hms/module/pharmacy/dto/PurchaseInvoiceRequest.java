package com.hospital.hms.module.pharmacy.dto;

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
public class PurchaseInvoiceRequest {
    private Long vendorId;
    private LocalDate invoiceDate;
    private String paymentMode;
    private String paymentStatus; // PENDING, PARTIAL, PAID
    private BigDecimal paidAmount;
    private String notes;
    private List<PurchaseInvoiceItemRequest> items;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PurchaseInvoiceItemRequest {
        private Long medicineId;
        private String batchNumber;
        private Integer quantity;
        private BigDecimal purchasePrice;
        private BigDecimal mrp;
        private LocalDate expiryDate;
        private BigDecimal discountPercent;
        private BigDecimal gstPercent;
    }
}
