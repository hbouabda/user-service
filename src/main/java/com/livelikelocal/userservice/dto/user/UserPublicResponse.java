package com.livelikelocal.userservice.dto.user;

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
public class UserPublicResponse {

    private UUID id;
    private String firstName;
    private String lastName;
    private Role role;
    private String avatarUrl;
    private LocalDateTime createdAt;
}
