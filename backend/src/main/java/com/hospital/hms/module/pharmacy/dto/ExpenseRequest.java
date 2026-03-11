package com.hospital.hms.module.pharmacy.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class ExpenseRequest {
    private String expenseCategory;
    private String title;
    private BigDecimal amount;
    private LocalDate expenseDate;
    private String paymentMode;
    private String referenceNumber;
    private String description;
    private String notes;
}
