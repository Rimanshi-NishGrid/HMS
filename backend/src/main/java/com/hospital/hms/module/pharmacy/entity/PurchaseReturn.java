package com.hospital.hms.module.pharmacy.entity;

import com.hospital.hms.common.entity.BaseEntity;
import com.hospital.hms.module.auth.entity.User;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "purchase_returns", schema = "hms")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PurchaseReturn extends BaseEntity {

    @Column(name = "return_number", unique = true, nullable = false, length = 50)
    private String returnNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vendor_id", nullable = false)
    private Vendor vendor;

    @Column(name = "return_date", nullable = false)
    private LocalDate returnDate;

    @Column(name = "returned_at")
    private LocalDateTime returnedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "processed_by", nullable = false)
    private User processedBy;

    @Column(name = "return_reason", nullable = false, columnDefinition = "TEXT")
    private String returnReason;

    @Column(name = "total_return_amount", precision = 10, scale = 2)
    private BigDecimal totalReturnAmount;

    @Builder.Default
    @Column(name = "credit_note_amount", precision = 10, scale = 2)
    private BigDecimal creditNoteAmount = BigDecimal.ZERO;

    @Builder.Default
    @Column(name = "status", length = 20)
    private String status = "PROCESSED";

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Builder.Default
    @OneToMany(mappedBy = "purchaseReturn", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PurchaseReturnItem> items = new ArrayList<>();
}