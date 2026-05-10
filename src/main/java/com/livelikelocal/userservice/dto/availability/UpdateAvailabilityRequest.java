package com.livelikelocal.userservice.dto.availability;

import jakarta.validation.constraints.Future;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateAvailabilityRequest {

    @Future(message = "La date de debut doit etre dans le futur")
    private LocalDateTime startDate;

    @Future(message = "La date de fin doit etre dans le futur")
    private LocalDateTime endDate;

    private Boolean isAvailable;
}