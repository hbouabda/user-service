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
public class RecentExperienceResponse {

    // === DONNÉES DE L'EXPÉRIENCE ===
    private UUID experienceId;
    private String title;
    private String description;
    private String duration;
    private Double price;
    private Integer maxParticipants;
    private String includes;
    private String meetingPoint;
    private boolean isActive;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // === DONNÉES DU GUIDE ===
    private UUID guideId;           // guideProfileId
    private UUID userId;            // userId du guide
    private String firstName;       // prénom du guide
    private String lastName;        // nom du guide
    private String avatarUrl;       // avatar du guide
    private String bio;             // bio complète du guide
    private String shortBio;        // bio courte du guide
    private String tagline;         // tagline du guide

    // Tarification et expérience
    private Double hourlyRate;      // prix horaire du guide
    private Double dailyRate;       // prix journalier du guide
    private Integer experienceYears; // années d'expérience
    private Integer toursCompleted;  // tours réalisés

    // Évaluations et certifications
    private Double averageRating;   // note moyenne du guide
    private Integer reviewCount;    // nombre d'avis
    private Boolean isVerified;     // guide vérifié
    private Boolean isCertified;    // guide certifié

    // Ville du guide
    private String cityName;        // nom de la ville
    private String country;         // pays
    private UUID cityId;           // ID de la ville

    // Compétences du guide
    private List<String> skills;    // liste des compétences

    // === ALBUM DE L'EXPÉRIENCE ===
    private PhotoAlbumResponse album; // album photos de l'expérience
}