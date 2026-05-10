package com.livelikelocal.userservice.domain;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;


@Entity
@Table(name = "\"user\"")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "user_id", columnDefinition = "uuid")
    private UUID userId;

    @Column(nullable = false)
    private String firstName;

    @Column(nullable = false)
    private String lastName;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    @Column(name = "avatar_url")
    private String avatarUrl;

    @Column(name = "phone", length = 20)
    private String phone; // Numéro de téléphone de l'utilisateur

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    // ===================== RELATIONS JPA =====================

    /**
     * Guide profile if user is a guide (AMATEUR_GUIDE or PRO_GUIDE)
     * Relation 1:0-1 (Un user peut avoir 0 ou 1 profil guide)
     */
    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private GuideProfile guideProfile;

    /**
     * Traveler preferences if user is a tourist
     * Relation 1:0-1 (Un user peut avoir 0 ou 1 préférences de voyage)
     */
    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private TravelerPreferences travelerPreferences;

    /**
     * Languages spoken by the user
     * Relation 1:N via table d'association user_language
     */
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<UserLanguage> languages = new ArrayList<>();

    // ===================== HELPER METHODS =====================

    /**
     * Check if user is a guide (AMATEUR_GUIDE or PRO_GUIDE)
     */
    public boolean isGuide() {
        return role == Role.AMATEUR_GUIDE || role == Role.PRO_GUIDE;
    }

    /**
     * Check if user is a tourist
     */
    public boolean isTourist() {
        return role == Role.TOURIST;
    }

    /**
     * Get full name (first + last name)
     */
    public String getFullName() {
        return firstName + " " + lastName;
    }

    /**
     * Get initials for avatar placeholder
     */
    public String getInitials() {
        return String.valueOf(firstName.charAt(0)) + lastName.charAt(0);
    }
}
