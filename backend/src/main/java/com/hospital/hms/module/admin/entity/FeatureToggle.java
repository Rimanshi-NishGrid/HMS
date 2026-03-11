package com.hospital.hms.module.admin.entity;

import com.hospital.hms.common.entity.BaseEntity;
import com.hospital.hms.module.auth.entity.User;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "feature_toggles", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"user_id", "feature_name"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FeatureToggle extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user; // SuperAdmin user

    @Column(name = "feature_name", nullable = false, length = 100)
    private String featureName; // PHARMACY_MODULE, LAB_MODULE, BILLING_MODULE, etc.

    @Builder.Default
    @Column(name = "is_enabled")
    private Boolean isEnabled = true;

    @Column(length = 200)
    private String description;
}
