package com.livelikelocal.userservice.dto.auth;

import com.livelikelocal.userservice.domain.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RegisterRequest {

    @NotBlank
    private String firstName;

    @NotBlank
    private String lastName;

    @Email @NotBlank
    private String email;

    @NotBlank
    private String password;

    private String phone; // Optionnel

    @NotNull
    private Role role; // TOURISTE / GUIDE_AMATEUR / GUIDE_PRO
}
