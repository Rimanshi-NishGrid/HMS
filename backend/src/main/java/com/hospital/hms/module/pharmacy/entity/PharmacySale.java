package com.hospital.hms.module.pharmacy.entity;

import com.hospital.hms.common.entity.BaseEntity;
import com.hospital.hms.module.auth.entity.User;
import com.hospital.hms.module.patient.entity.Patient;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "pharmacy_sales")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PharmacySale extends BaseEntity {

    @Column(name = "sale_number", unique = true, nullable = false, length = 50)
    private String saleNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id")
    private Patient patient;

    @Column(name = "patient_category", nullable = false, length = 30)
    private String patientCategory; // OPD, IPD, DAY_CARE, EMERGENCY, NON_REGISTERED

    @Column(name = "patient_name", length = 200)
    private String patientName; // For non-registered patients

    @Column(name = "patient_contact", length = 20)
    private String patientContact; // For non-registered patients

    @Column(name = "sale_date", nullable = false)
    private LocalDateTime saleDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sold_by", nullable = false)
    private User soldBy;

    @Column(name = "total_amount", precision = 10, scale = 2)
    private BigDecimal totalAmount;

    @Builder.Default
    @Column(name = "discount_amount", precision = 10, scale = 2)
    private BigDecimal discountAmount = BigDecimal.ZERO;

    @Column(name = "tax_amount", precision = 10, scale = 2)
    private BigDecimal taxAmount;

    @Column(name = "net_amount", precision = 10, scale = 2)
    private BigDecimal netAmount;

    @Column(name = "payment_mode", length = 20)
    private String paymentMode; // CASH, CARD, UPI, IPD_BILLING

    @Builder.Default
    @Column(name = "status", length = 20)
    private String status = "COMPLETED";

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Builder.Default
    @OneToMany(mappedBy = "sale", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PharmacySaleItem> items = new ArrayList<>();
}
