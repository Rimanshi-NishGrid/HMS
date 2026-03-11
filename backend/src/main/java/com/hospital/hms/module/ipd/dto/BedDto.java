package com.hospital.hms.module.ipd.dto;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BedDto {
    private Long id;
    private Long wardId;
    private String wardName;
    private String bedNumber;
    private String bedType;
    private String status;
    private Boolean isActive;
    private String notes;
}