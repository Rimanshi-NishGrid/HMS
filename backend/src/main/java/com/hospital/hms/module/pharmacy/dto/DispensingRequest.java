package com.hospital.hms.module.pharmacy.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DispensingRequest {

    private String billNumber;
    
    @NotBlank(message = "Customer name is required")
    private String customerName;
    
    private String customerPhone;

    private Long patientId; // Optional now

    private Long prescriptionId;

    @NotNull(message = "Dispensing date is required")
    private LocalDate dispensingDate;
    
    private String paymentMode = "CASH";

    @NotEmpty(message = "At least one medicine must be dispensed")
    private List<DispensingItemDto> items;

    private BigDecimal discountAmount = BigDecimal.ZERO;
    
    private BigDecimal gstAmount = BigDecimal.ZERO;
    
    private BigDecimal totalAmount = BigDecimal.ZERO;

    private String notes;
}
