package com.hospital.hms.module.admin.entity;

import com.hospital.hms.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "permissions", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"module", "action"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Permission extends BaseEntity {

    @Column(nullable = false, length = 50)
    private String module; // PHARMACY, OPD, LAB, BILLING, ADMIN, etc.

    @Column(nullable = false, length = 20)
    private String action; // CREATE, READ, UPDATE, DELETE, MANAGE

    @Column(length = 200)
    private String description;

    @Builder.Default
    @Column(name = "is_active")
    private Boolean isActive = true;
}
