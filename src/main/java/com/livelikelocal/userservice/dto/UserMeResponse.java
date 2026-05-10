package com.livelikelocal.userservice.dto;

import com.livelikelocal.userservice.domain.Role;
import com.livelikelocal.userservice.dto.user.TravelerPreferencesDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserMeResponse {

    private UUID id;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private Role role;
    private TravelerPreferencesDto travelPreferences;
}
