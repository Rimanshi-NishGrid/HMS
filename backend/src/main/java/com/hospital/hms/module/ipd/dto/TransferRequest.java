package com.hospital.hms.module.ipd.dto;

import jakarta.validation.constraints.NotNull;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransferRequest {
    @NotNull private Long newBedId;
    @NotNull private String reason;
}