package com.livelikelocal.userservice.dto;

import com.livelikelocal.userservice.domain.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserResponse {

    private UUID userId;
    private String firstName;
    private String lastName;
    private String email;
    private Role role;
    private String avatarUrl;
    private String phone;
    private LocalDateTime createdAt;
}