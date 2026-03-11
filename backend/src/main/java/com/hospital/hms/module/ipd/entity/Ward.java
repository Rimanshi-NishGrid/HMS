package com.hospital.hms.module.ipd.entity;

import com.hospital.hms.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "wards", schema = "hms")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Ward extends BaseEntity {

    @Column(name = "ward_number", unique = true, nullable = false, length = 50)
    private String wardNumber;

    @Column(name = "ward_name", nullable = false)
    private String wardName;

    @Column(name = "ward_type", nullable = false)
    private String wardType; // GENERAL, PRIVATE, ICU, NICU, PICU, CCU

    @Column(name = "total_beds", nullable = false)
    private Integer totalBeds;

    @Column(name = "available_beds", nullable = false)
    private Integer availableBeds;

    @Column(name = "floor_number")
    private Integer floorNumber;

    @Column(name = "department")
    private String department; // MEDICINE, SURGERY, PEDIATRICS, GYNECOLOGY, etc.

    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Builder.Default
    @OneToMany(mappedBy = "ward", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Bed> beds = new ArrayList<>();
}