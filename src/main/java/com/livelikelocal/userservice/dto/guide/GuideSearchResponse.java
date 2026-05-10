package com.livelikelocal.userservice.dto.guide;

import com.livelikelocal.userservice.dto.CityResponse;
import com.livelikelocal.userservice.dto.UserResponse;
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
public class GuideSearchResponse {

    // Identifiants
    private UUID id;  // guideProfileId
    private UUID userId;
    private UserResponse user;

    // Informations de base (depuis User)
    private String firstName;
    private String lastName;
    private String email;
    private String avatarUrl;

    // Informations guide (depuis GuideProfile)
    private String bio;
    private String description; // alias pour bio
    private String tagline;
    private String shortBio;
    private String guideType;

    // Expérience et performance
    private Integer experience; // alias pour experienceYears
    private Integer experienceYears;
    private Integer toursCompleted;
    private String typicalDuration;

    // Tarification
    private Double hourlyRate;
    private Double dailyRate;
    private String currency;

    // Évaluations
    private Double rating; // alias pour averageRating
    private Double averageRating;
    private Integer reviewCount;

    // Certifications
    private Boolean verified; // alias pour isVerified
    private Boolean certified; // alias pour isCertified
    private boolean isVerified;
    private boolean isCertified;

    // Localisation
    private CityResponse city;
    private UUID cityId;
    private String cityName;
    private String country;

    // Hébergement
    private Boolean offersHosting;
    private Double hostingPrice;
    private String hostingDescription;

    // Collections
    private List<String> languages;
    private List<String> skills;
    private List<LocalExperienceResponse> experiences;
    private List<PhotoAlbumResponse> albums;

    // Métadonnées
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Champ côté client (ne vient pas du backend)
    private Boolean isFavorite;
}
