package com.hospital.hms.module.lab.entity;

import com.hospital.hms.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "lab_result_parameters")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LabResultParameter extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "lab_result_id", nullable = false)
    private LabResult labResult;

    @Column(name = "parameter_name", nullable = false)
    private String parameterName;

    @Column(name = "value")
    private String value;

    @Column(name = "unit")
    private String unit;

    @Column(name = "normal_range")
    private String normalRange;

    @Builder.Default
    @Column(name = "is_abnormal")
    private Boolean isAbnormal = false;

    @Builder.Default
    @Column(name = "is_critical")
    private Boolean isCritical = false;

    @Column(name = "critical_low")
    private String criticalLow;

    @Column(name = "critical_high")
    private String criticalHigh;

    @Column(name = "remarks")
    private String remarks;
}
