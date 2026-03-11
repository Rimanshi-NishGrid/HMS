package com.hospital.hms.module.pharmacy.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class IncomeRequest {
    private String incomeCategory;
    private String title;
    private BigDecimal amount;
    private LocalDate incomeDate;
    private String paymentMode;
    private String referenceNumber;
    private String description;
    private String notes;
}
