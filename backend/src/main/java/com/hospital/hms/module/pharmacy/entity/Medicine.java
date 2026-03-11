package com.hospital.hms.module.pharmacy.entity;

import com.hospital.hms.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "medicines")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Medicine extends BaseEntity {

    @Column(name = "medicine_code", unique = true, nullable = false, length = 50)
    private String medicineCode;

    @Column(name = "medicine_name", nullable = false, length = 200)
    private String medicineName;

    @Column(name = "generic_name", length = 200)
    private String genericName;

    @Column(name = "category", length = 100)
    private String category;  // TABLET, CAPSULE, SYRUP, INJECTION, OINTMENT, etc.

    @Column(name = "brand", length = 200)
    private String brand;  // Medicine brand/company

    @Column(name = "manufacturer", length = 200)
    private String manufacturer;

    @Column(name = "strength", length = 50)
    private String strength;  // e.g., 500mg, 10ml

    @Column(name = "rack_number", length = 50)
    private String rackNumber;  // Storage location/rack number

    @Column(name = "unit", length = 20)
    private String unit;  // STRIP, BOTTLE, VIAL, TUBE, etc.

    @Column(name = "batch_number", length = 100)
    private String batchNumber;

    @Column(name = "gst_percentage", precision = 5, scale = 2)
    private BigDecimal gstPercentage;  // GST percentage (5%, 12%, 18%, etc.)

    @Column(name = "purchase_price", precision = 10, scale = 2)
    private BigDecimal purchasePrice;  // Price at which medicine was purchased

    @Column(name = "unit_price", precision = 10, scale = 2)
    private BigDecimal unitPrice;

    @Column(name = "mrp", precision = 10, scale = 2)
    private BigDecimal mrp;  // Maximum Retail Price

    @Column(name = "sell_price", precision = 10, scale = 2)
    private BigDecimal sellPrice;  // Actual selling price to customer

    // Profit is calculated as: sell_price - purchase_price
    @Column(name = "profit", precision = 10, scale = 2, insertable = false, updatable = false)
    private BigDecimal profit;  // Auto-calculated by database

    // Stock levels
    @Builder.Default
    @Column(name = "available_quantity")
    private Integer availableQuantity = 0;

    @Builder.Default
    @Column(name = "reserved_quantity")
    private Integer reservedQuantity = 0;

    @Builder.Default
    @Column(name = "minimum_stock_level")
    private Integer minimumStockLevel = 10;

    @Builder.Default
    @Column(name = "reorder_level")
    private Integer reorderLevel = 20;

    // Storage and prescription info
    @Column(name = "storage_conditions", length = 200)
    private String storageConditions;

    @Column(name = "manufacturing_date")
    private LocalDate manufacturingDate;

    @Column(name = "expiry_date")
    private LocalDate expiryDate;

    @Column(name = "composition", columnDefinition = "TEXT")
    private String composition;

    @Builder.Default
    @Column(name = "prescription_required")
    private Boolean prescriptionRequired = true;

    @Builder.Default
    @Column(name = "is_active")
    private Boolean isActive = true;

    @Builder.Default
    @Column(name = "is_discontinued")
    private Boolean isDiscontinued = false;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "side_effects", columnDefinition = "TEXT")
    private String sideEffects;

    @Column(name = "dosage_instructions", columnDefinition = "TEXT")
    private String dosageInstructions;

    // File upload fields for invoice/documents
    @Column(name = "invoice_document_path", length = 500)
    private String invoiceDocumentPath;

    @Column(name = "invoice_document_name", length = 255)
    private String invoiceDocumentName;

    @Column(name = "invoice_document_type", length = 50)
    private String invoiceDocumentType;

    @Column(name = "invoice_document_size")
    private Long invoiceDocumentSize;

    @Builder.Default
    @Column(name = "payment_status", length = 50)
    private String paymentStatus = "PENDING"; // PENDING, PAID, PARTIAL

    @Column(name = "payment_reference", length = 100)
    private String paymentReference;

    // Patient category field
    @Builder.Default
    @Column(name = "patient_category", length = 50)
    private String patientCategory = "WALKING_CUSTOMER"; // OPD, IPD, DAYCARE, EMERGENCY, WALKING_CUSTOMER
}