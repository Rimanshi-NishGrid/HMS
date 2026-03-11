package com.hospital.hms.module.lab.entity;

import com.hospital.hms.common.entity.BaseEntity;
import com.hospital.hms.module.appointment.entity.Appointment;
import com.hospital.hms.module.auth.entity.User;
import com.hospital.hms.module.opd.entity.OpdVisit;
import com.hospital.hms.module.patient.entity.Patient;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "lab_orders")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LabOrder extends BaseEntity {

    @Column(name = "order_number", unique = true, nullable = false, length = 50)
    private String orderNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id", nullable = false)
    private Patient patient;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ordered_by", nullable = false)
    private User orderedBy;  // Doctor who ordered

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "appointment_id")
    private Appointment appointment;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "opd_visit_id")
    private OpdVisit opdVisit;

    @Column(name = "order_date", nullable = false)
    private LocalDate orderDate;

    @Builder.Default
    @Column(name = "status", length = 20)
    private String status = "ORDERED";  // ORDERED, COLLECTED, IN_PROGRESS, COMPLETED, CANCELLED
    
    @Builder.Default
    @Column(name = "priority", length = 20)
    private String priority = "ROUTINE";  // ROUTINE, URGENT, STAT

    // Sample collection
    @Column(name = "sample_collected_at")
    private LocalDateTime sampleCollectedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sample_collected_by")
    private User sampleCollectedBy;

    @Column(name = "sample_barcode", length = 50)
    private String sampleBarcode;
    
    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    // Amounts
    @Column(name = "total_amount", precision = 10, scale = 2)
    private BigDecimal totalAmount;

    @Builder.Default
    @Column(name = "is_urgent")
    private Boolean isUrgent = false;

    @Column(name = "clinical_notes", columnDefinition = "TEXT")
    private String clinicalNotes;

    @Column(columnDefinition = "TEXT")
    private String notes;

    // Items
    @Builder.Default
    @OneToMany(mappedBy = "labOrder", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<LabOrderItem> items = new ArrayList<>();
}