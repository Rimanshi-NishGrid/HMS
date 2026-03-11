package com.hospital.hms.module.lab.entity;

import com.hospital.hms.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "lab_order_items")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LabOrderItem extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "lab_order_id", nullable = false)
    private LabOrder labOrder;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "test_template_id", nullable = false)
    private LabTestTemplate testTemplate;

    @Column(name = "test_name", nullable = false, length = 200)
    private String testName;

    @Column(name = "test_code", length = 50)
    private String testCode;

    @Column(name = "price", precision = 10, scale = 2)
    private BigDecimal price;

    @Builder.Default
    @Column(name = "status", length = 20)
    private String status = "PENDING";  // PENDING, IN_PROGRESS, COMPLETED

    @Column(columnDefinition = "TEXT")
    private String notes;
    
    @OneToOne(mappedBy = "labOrderItem", cascade = CascadeType.ALL, orphanRemoval = true)
    private LabResult labResult;
}