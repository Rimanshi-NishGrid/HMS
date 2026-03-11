package com.hospital.hms.module.pharmacy.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SalesInvoiceResponse {
    private Long id;
    private String billNumber;
    private String customerName;
    private String customerPhone;
    private Long patientId;
    private LocalDateTime billDate;
    private BigDecimal totalAmount;
    private BigDecimal discountPercent;
    private BigDecimal discountAmount;
    private BigDecimal gstAmount;
    private BigDecimal netAmount;
    private String paymentStatus;
    private String paymentMode;
    private BigDecimal paidAmount;
    private BigDecimal balanceAmount;
    private String createdByName;
    private List<SalesInvoiceItemResponse> items;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SalesInvoiceItemResponse {
        private Long id;
        private Long medicineId;
        private String medicineName;
        private String batchNumber;
        private String barcode;
        private Integer quantity;
        private BigDecimal mrp;
        private BigDecimal sellingPrice;
        private BigDecimal discountPercent;
        private BigDecimal discountAmount;
        private BigDecimal gstPercent;
        private BigDecimal gstAmount;
        private BigDecimal totalAmount;
    }
}
