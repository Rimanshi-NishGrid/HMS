package com.hospital.hms.module.lab.dto;

import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LabOrderResponse {

    private Long id;
    private String orderNumber;
    private Long patientId;
    private String patientName;
    private String patientUhid;
    private Long doctorId;
    private String doctorName;
    private LocalDate orderDate;
    private String priority;
    private String status;
    private String clinicalNotes;
    private LocalDateTime sampleCollectedAt;
    private String sampleCollectedByName;
    private LocalDateTime completedAt;
    private List<LabOrderItemDto> items;
    private String notes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LabOrderItemDto {
        private Long id;
        private Long testTemplateId;
        private String testCode;
        private String testName;
        private String testCategory;
        private String status;
        private String notes;
        private boolean hasResult;
    }
}
