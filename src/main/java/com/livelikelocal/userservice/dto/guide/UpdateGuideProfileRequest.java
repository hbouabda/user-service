package com.livelikelocal.userservice.dto.guide;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateGuideProfileRequest {

    @Size(max = 1000, message = "La bio ne doit pas dépasser 1000 caractères")
    private String bio;

    @Size(max = 150, message = "Le tagline ne doit pas dépasser 150 caractères")
    private String tagline;

    @Size(max = 200, message = "La bio courte ne doit pas dépasser 200 caractères")
    private String shortBio;

    private Integer experienceYears;

    private Integer toursCompleted;

    @Size(max = 20, message = "La durée typique ne doit pas dépasser 20 caractères")
    private String typicalDuration;

    @DecimalMin(value = "0.0", message = "Le tarif horaire doit être positif")
    private Double hourlyRate;

    @DecimalMin(value = "0.0", message = "Le tarif journalier doit être positif")
    private Double dailyRate;

    private UUID cityId;

    private List<String> skills;

    private List<LanguageRequest> languages;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class LanguageRequest {
        private String code;
        private String level; // NATIVE, FLUENT, INTERMEDIATE, BASIC
    }
}
