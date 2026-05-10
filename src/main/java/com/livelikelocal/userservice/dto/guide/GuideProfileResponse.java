package com.livelikelocal.userservice.dto.guide;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GuideProfileResponse {

    private UUID id;
    private UUID userId;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private String avatarUrl;
    private String bio;
    private String tagline;
    private String shortBio;
    private String guideType;
    private Integer experienceYears;
    private Integer toursCompleted;
    private String typicalDuration;
    private Double hourlyRate;
    private Double dailyRate;
    private Double averageRating;
    private Integer reviewCount;
    private boolean isVerified;
    private boolean isCertified;
    private CityDto city;
    private List<LanguageDto> languages;
    private List<String> skills;
    private LocalDateTime memberSince;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class CityDto {
        private UUID id;
        private String name;
        private String country;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class LanguageDto {
        private String code;
        private String name;
        private String level;
    }
}
