package com.livelikelocal.userservice.domain;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "guide_profile")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GuideProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "guide_profile_id", columnDefinition = "uuid")
    private UUID guideProfileId;

    @OneToOne(optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(name = "guide_type", nullable = false)
    private String guideType; // "AMATEUR" ou "PRO"

    @Column(columnDefinition = "TEXT")
    private String bio;

    @Column(name = "tagline", length = 150)
    private String tagline; // Phrase d'accroche courte et attractive

    @Column(name = "short_bio", length = 200)
    private String shortBio; // Résumé court pour affichage sur les cartes

    @Column(name = "experience_years")
    private Integer experienceYears; // Années d'expérience

    @Column(name = "tours_completed")
    private Integer toursCompleted; // Nombre de tours réalisés

    @Column(name = "typical_duration", length = 20)
    private String typicalDuration; // Durée typique ex: "2-4h", "journée"

    @Column(name = "hourly_rate")
    private Double hourlyRate;

    @Column(name = "daily_rate")
    private Double dailyRate;

    @Column(name = "average_rating")
    private Double averageRating;

    @Column(name = "review_count")
    private Integer reviewCount = 0;

    @Column(name = "is_verified", nullable = false)
    private boolean isVerified = false;

    @Column(name = "is_certified", nullable = false)
    private boolean isCertified = false;

    @ManyToOne(optional = false)
    @JoinColumn(name = "city_id")
    private City city;

    @Column(name = "currency", length = 3)
    @Builder.Default
    private String currency = "EUR"; // Devise par défaut

    @Column(name = "offers_hosting")
    @Builder.Default
    private boolean offersHosting = false;

    @Column(name = "hosting_price")
    private Double hostingPrice;

    @Column(name = "hosting_description", columnDefinition = "TEXT")
    private String hostingDescription;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // Relations avec les nouvelles entités
    @OneToMany(mappedBy = "guideProfile", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<LocalExperience> experiences = new ArrayList<>();

    @OneToMany(mappedBy = "guideProfile", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<PhotoAlbum> albums = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // ===================== HELPER METHODS =====================

    /**
     * Check if guide is professional (PRO type)
     */
    public boolean isProfessional() {
        return "PRO".equals(guideType);
    }

    /**
     * Check if guide is amateur
     */
    public boolean isAmateur() {
        return "AMATEUR".equals(guideType);
    }

    /**
     * Check if guide is verified
     */
    public boolean isVerified() {
        return isVerified;
    }

    /**
     * Check if guide offers accommodation
     */
    public boolean offersAccommodation() {
        return offersHosting;
    }

    /**
     * Get guide's full name from user
     */
    public String getFullName() {
        return user != null ? user.getFullName() : "";
    }

    /**
     * Get guide's initials from user
     */
    public String getInitials() {
        return user != null ? user.getInitials() : "";
    }

    /**
     * Get guide's email from user
     */
    public String getEmail() {
        return user != null ? user.getEmail() : "";
    }

    /**
     * Get location text (city, country)
     */
    public String getLocationText() {
        return city != null ? city.getCityName() + ", " + city.getCountry() : "";
    }

    /**
     * Get formatted rating (e.g., "4.5/5")
     */
    public String getFormattedRating() {
        if (averageRating == null || averageRating == 0) {
            return "Pas encore noté";
        }
        return String.format("%.1f/5 (%d avis)", averageRating, reviewCount);
    }

    /**
     * Get experience level text
     */
    public String getExperienceText() {
        if (experienceYears == null || experienceYears == 0) {
            return "Nouveau guide";
        }
        return experienceYears + " an" + (experienceYears > 1 ? "s" : "") + " d'expérience";
    }

    /**
     * Get price range text
     */
    public String getPriceRangeText() {
        StringBuilder sb = new StringBuilder();
        if (hourlyRate != null && hourlyRate > 0) {
            sb.append(String.format("%.0f%s/h", hourlyRate, currency));
        }
        if (dailyRate != null && dailyRate > 0) {
            if (sb.length() > 0) sb.append(" - ");
            sb.append(String.format("%.0f%s/jour", dailyRate, currency));
        }
        return sb.length() > 0 ? sb.toString() : "Prix sur demande";
    }

    /**
     * Get active experiences count
     */
    public long getActiveExperiencesCount() {
        return experiences.stream().filter(LocalExperience::isActive).count();
    }

    /**
     * Get public albums count
     */
    public long getPublicAlbumsCount() {
        return albums.stream().filter(PhotoAlbum::isPublic).count();
    }

    /**
     * Check if guide has active experiences
     */
    public boolean hasActiveExperiences() {
        return getActiveExperiencesCount() > 0;
    }

    /**
     * Check if guide has public albums
     */
    public boolean hasPublicAlbums() {
        return getPublicAlbumsCount() > 0;
    }
}
