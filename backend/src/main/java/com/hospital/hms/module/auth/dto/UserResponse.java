package com.hospital.hms.module.auth.dto;

import com.hospital.hms.common.enums.UserStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserResponse {

    private Long id;
    private String username;
    private String email;
    private String firstName;
    private String lastName;
    private String mobile;
    private UserStatus status;
    private List<String> roles;
    private Long hospitalId;
    private LocalDateTime lastLogin;
    private LocalDateTime createdAt;
}