package com.livelikelocal.userservice.domain;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "local_experience")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LocalExperience {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "experience_id", columnDefinition = "uuid")
    private UUID experienceId;

    @ManyToOne(optional = false)
    @JoinColumn(name = "guide_profile_id", nullable = false)
    private GuideProfile guideProfile;

    @Column(name = "title", nullable = false, length = 200)
    private String title;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "duration", length = 50)
    private String duration; // "2h", "demi-journée", etc.

    @Column(name = "price")
    private Double price;

    @Column(name = "max_participants")
    private Integer maxParticipants;

    @Column(name = "includes", columnDefinition = "TEXT")
    private String includes; // Ce qui est inclus dans l'expérience

    @Column(name = "meeting_point", length = 500)
    private String meetingPoint;

    @Column(name = "is_active")
    @Builder.Default
    private boolean isActive = true;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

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

    // ===================== RELATIONS =====================

    /**
     * Albums photos associés à cette expérience
     * Relation 1:N (une expérience peut avoir plusieurs albums)
     */
    @OneToMany(mappedBy = "experience", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<PhotoAlbum> albums = new ArrayList<>();

    // ===================== HELPER METHODS =====================

    /**
     * Check if experience is active
     */
    public boolean isActive() {
        return isActive;
    }

    /**
     * Get albums count for this experience
     */
    public int getAlbumsCount() {
        return albums.size();
    }

    /**
     * Check if experience has albums
     */
    public boolean hasAlbums() {
        return !albums.isEmpty();
    }

    /**
     * Get formatted price with currency
     */
    public String getFormattedPrice() {
        if (price == null || price == 0) {
            return "Prix sur demande";
        }
        return String.format("%.0f€", price);
    }

    /**
     * Get experience type based on duration
     */
    public String getExperienceType() {
        if (duration == null) return "Non spécifié";

        String dur = duration.toLowerCase();
        if (dur.contains("1h") || dur.contains("30min")) {
            return "Court";
        } else if (dur.contains("2h") || dur.contains("3h")) {
            return "Moyen";
        } else if (dur.contains("journée") || dur.contains("day") || dur.contains("4h")) {
            return "Long";
        }
        return "Variable";
    }
}