package com.hospital.hms.module.pharmacy.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VendorDto {

    private Long id;

    private String vendorCode;

    @NotBlank(message = "Vendor name is required")
    private String vendorName;

    private String contactPerson;

    @Pattern(regexp = "^$|^[0-9]{10}$", message = "Phone must be 10 digits or empty")
    private String phone;

    @Email(message = "Invalid email format")
    private String email;

    private String address;
    private String city;
    private String state;
    private String pincode;

    private String gstNumber;
    private String drugLicenseNumber;

    private String paymentTerms;

    @Min(value = 0, message = "Credit days must be non-negative")
    private Integer creditDays;

    @Builder.Default
    private Boolean isActive = true;

    private String notes;
}