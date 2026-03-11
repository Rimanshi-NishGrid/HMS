package com.hospital.hms.module.admin.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DeletionRequestResponse {

    private Long id;
    private String requestNumber;
    private String requestedByName;
    private Long requestedById;
    private LocalDateTime requestDate;
    private String entityType;
    private Long entityId;
    private Map<String, Object> entityDetails;
    private String departmentCode;
    private String departmentName;
    private String reason;
    private String status;
    private String reviewedByName;
    private LocalDateTime reviewDate;
    private String reviewComments;
}
