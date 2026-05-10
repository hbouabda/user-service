package com.livelikelocal.userservice.dto.guide;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Version allégée du guide avec ses expériences mais sans les albums photos
 * Optimisé pour un chargement initial rapide
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GuideWithExperiencesLightResponse {

    // === DONNÉES DU GUIDE ===
    private UUID id;                    // guideProfileId
    private UUID userId;                // userId du guide
    private String firstName;           // prénom du guide
    private String lastName;            // nom du guide
    private String email;               // email du guide
    private String role;                // rôle du guide (PRO_GUIDE, AMATEUR_GUIDE)
    private String phone;               // téléphone du guide
    private String avatarUrl;           // avatar du guide
    private String bio;                 // biographie complète
    private String tagline;             // tagline du guide
    private String shortBio;            // bio courte du guide
    private String guideType;           // type de guide
    private Integer experienceYears;    // années d'expérience
    private Integer toursCompleted;     // nombre de tours complétés
    private String typicalDuration;     // durée typique
    private Double hourlyRate;          // tarif horaire
    private Double dailyRate;           // tarif journalier
    private boolean isVerified;         // guide vérifié
    private boolean isCertified;        // guide certifié
    private LocalDateTime memberSince;  // membre depuis

    // Localisation (regroupée dans CityDto)
    private CityDto city;

    // Compétences et langues
    private List<String> skills;        // liste des compétences
    private List<LanguageDto> languages; // langues parlées

    // Évaluations
    private Double averageRating;       // note moyenne du guide
    private Integer reviewCount;        // nombre d'avis

    // === EXPÉRIENCES DU GUIDE (SANS ALBUMS) ===
    private List<ExperienceLightDto> experiences;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ExperienceLightDto {
        private UUID experienceId;
        private String title;
        private String description;
        private String duration;
        private Double price;
        private Integer maxParticipants;
        private String includes;
        private String meetingPoint;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
        private boolean active;
        private Integer albumCount;      // Nombre d'albums pour cette expérience
    }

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