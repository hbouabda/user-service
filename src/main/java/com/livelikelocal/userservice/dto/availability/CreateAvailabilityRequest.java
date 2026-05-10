package com.livelikelocal.userservice.dto.availability;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateAvailabilityRequest {

    @NotNull(message = "La date de debut est obligatoire")
    @Future(message = "La date de debut doit etre dans le futur")
    private LocalDateTime startDate;

    @NotNull(message = "La date de fin est obligatoire")
    @Future(message = "La date de fin doit etre dans le futur")
    private LocalDateTime endDate;

    @Builder.Default
    private Boolean isAvailable = true;
}