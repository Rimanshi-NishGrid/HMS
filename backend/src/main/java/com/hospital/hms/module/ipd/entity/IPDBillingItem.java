package com.hospital.hms.module.ipd.entity;

import com.hospital.hms.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "ipd_billing_items", schema = "hms")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class IPDBillingItem extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ipd_billing_id", nullable = false)
    private IPDBilling ipdBilling;

    @Column(name = "item_type", nullable = false)
    private String itemType; // ROOM_CHARGE, CONSULTATION, PROCEDURE, MEDICINE, TEST, NURSING_CARE, OTHER

    @Column(name = "item_name", nullable = false)
    private String itemName;

    @Column(name = "quantity", nullable = false)
    private Integer quantity;

    @Column(name = "unit_price", precision = 10, scale = 2, nullable = false)
    private BigDecimal unitPrice;

    @Column(name = "total_price", precision = 10, scale = 2, nullable = false)
    private BigDecimal totalPrice;

    @Column(columnDefinition = "TEXT")
    private String description;
}