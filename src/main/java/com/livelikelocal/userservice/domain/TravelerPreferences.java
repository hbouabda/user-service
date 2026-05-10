package com.livelikelocal.userservice.domain;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "traveler_preferences")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TravelerPreferences {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "preference_id", columnDefinition = "uuid")
    private UUID preferenceId;

    @OneToOne(optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(name = "preferred_language", length = 10)
    private String preferredLanguage;

    @Column(name = "budget_range_min")
    private Double budgetRangeMin;

    @Column(name = "budget_range_max")
    private Double budgetRangeMax;

    @Column(name = "preferred_duration", length = 20)
    private String preferredDuration;

    @Column(name = "interests", columnDefinition = "TEXT[]")
    private String[] interests;

    @Column(name = "travel_style", length = 50)
    private String travelStyle;

    @Column(name = "group_size")
    private Integer groupSize;

    @Column(name = "accessibility_needs", columnDefinition = "TEXT")
    private String accessibilityNeeds;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
