package com.hospital.hms.module.admin.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PermissionDto {
    private Long id;
    private String module;
    private String action;
    private String description;
    private Boolean isActive;
    private String departmentCode;
    private String departmentName;
}
