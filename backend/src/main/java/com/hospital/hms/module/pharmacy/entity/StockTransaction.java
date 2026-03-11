package com.hospital.hms.module.pharmacy.entity;

import com.hospital.hms.common.entity.BaseEntity;
import com.hospital.hms.module.auth.entity.User;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "stock_transactions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StockTransaction extends BaseEntity {

    @Column(name = "transaction_number", unique = true, nullable = false, length = 50)
    private String transactionNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "medicine_id", nullable = false)
    private Medicine medicine;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "batch_id")
    private MedicineBatch batch;

    @Column(name = "transaction_type", nullable = false, length = 20)
    private String transactionType;  // IN, OUT

    @Column(name = "transaction_category", length = 50)
    private String transactionCategory;  // PURCHASE, DISPENSING, RETURN, ADJUSTMENT, WASTAGE, EXPIRED

    @Column(name = "quantity", nullable = false)
    private Integer quantity;

    @Column(name = "unit_price", precision = 10, scale = 2)
    private BigDecimal unitPrice;

    @Column(name = "total_amount", precision = 10, scale = 2)
    private BigDecimal totalAmount;

    @Column(name = "transaction_date", nullable = false)
    private LocalDateTime transactionDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "performed_by", nullable = false)
    private User performedBy;

    @Column(name = "reference_type", length = 50)
    private String referenceType;  // DISPENSING, PURCHASE_ORDER, ADJUSTMENT

    @Column(name = "reference_id")
    private Long referenceId;

    @Column(name = "remarks", columnDefinition = "TEXT")
    private String remarks;
}