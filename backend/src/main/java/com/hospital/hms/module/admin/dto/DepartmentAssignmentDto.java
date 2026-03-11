package com.hospital.hms.module.admin.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DepartmentAssignmentDto {

    @NotBlank(message = "Department code is required")
    private String departmentCode;

    private String departmentName;

    @Builder.Default
    private Boolean canCreate = true;

    @Builder.Default
    private Boolean canUpdate = true;

    @Builder.Default
    private Boolean canDelete = false;  // Always false for Sub Admins
}
