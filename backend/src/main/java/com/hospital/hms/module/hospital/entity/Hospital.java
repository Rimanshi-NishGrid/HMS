package com.hospital.hms.module.hospital.entity;

import com.hospital.hms.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "hospitals")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Hospital extends BaseEntity {

    @Column(name = "hospital_name", nullable = false, length = 100)
    private String hospitalName;

    @Column(length = 200)
    private String address;

    @Column(length = 50)
    private String city;

    @Column(length = 50)
    private String state;

    @Column(length = 10)
    private String pincode;

    @Column(name = "contact_number", length = 15)
    private String contactNumber;

    @Column(length = 100)
    private String email;

    @Builder.Default
    @Column(length = 20)
    private String status = "ACTIVE";
}
