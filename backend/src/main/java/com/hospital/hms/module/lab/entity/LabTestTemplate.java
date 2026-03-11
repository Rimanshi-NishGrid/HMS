package com.hospital.hms.module.lab.entity;

import com.hospital.hms.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Entity
@Table(name = "lab_test_templates")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LabTestTemplate extends BaseEntity {

    @Column(name = "test_code", unique = true, nullable = false, length = 50)
    private String testCode;

    @Column(name = "test_name", nullable = false, length = 200)
    private String testName;

    @Column(name = "test_category", nullable = false, length = 100)
    private String testCategory;  // BLOOD, URINE, RADIOLOGY, PATHOLOGY, MICROBIOLOGY, etc.

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "price", nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Column(name = "turnaround_time_hours")
    private Integer turnaroundTime;  // Expected hours to complete

    @Column(name = "sample_type", length = 100)
    private String sampleType;  // Blood, Urine, Stool, Sputum, etc.

    @Column(name = "preparation_instructions", columnDefinition = "TEXT")
    private String preparationInstructions;  // Fasting required, etc.

    @Builder.Default
    @Column(name = "is_active")
    private Boolean isActive = true;

    // Parameters for this test (e.g., Hemoglobin, WBC, RBC for CBC)
    @Builder.Default
    @ElementCollection
    @CollectionTable(name = "lab_test_parameters",
            joinColumns = @JoinColumn(name = "test_template_id"))
    @Column(name = "parameter_name")
    private List<String> parameters = new ArrayList<>();

    // Critical value ranges for parameters
    @Builder.Default
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "lab_test_critical_ranges",
            joinColumns = @JoinColumn(name = "test_template_id"))
    @MapKeyColumn(name = "parameter_name")
    @Column(name = "critical_range")
    private Map<String, String> criticalRanges = new HashMap<>();
}