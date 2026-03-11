package com.hospital.hms.module.ipd.dto;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WardDto {
    private Long id;
    private String wardNumber;
    private String wardName;
    private String wardType;
    private Integer totalBeds;
    private Integer availableBeds;
    private Integer floorNumber;
    private String department;
    private Boolean isActive;
    private String description;
}