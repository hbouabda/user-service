package com.livelikelocal.userservice.domain;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "photo_album")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PhotoAlbum {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "album_id", columnDefinition = "uuid")
    private UUID albumId;

    @ManyToOne(optional = false)
    @JoinColumn(name = "guide_profile_id", nullable = false)
    private GuideProfile guideProfile;

    @ManyToOne(optional = true)
    @JoinColumn(name = "experience_id")
    private LocalExperience experience;

    @Column(name = "title", nullable = false, length = 200)
    private String title;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "cover_image_url", length = 500)
    private String coverImageUrl;

    @Column(name = "is_public")
    @Builder.Default
    private boolean isPublic = true;

    @Column(name = "order_index")
    @Builder.Default
    private Integer orderIndex = 0; // Pour l'ordre d'affichage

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
     * Photos in this album (normalized from image_urls)
     * Relation 1:N (one album can have multiple photos)
     */
    @OneToMany(mappedBy = "album", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @OrderBy("orderIndex ASC")
    @Builder.Default
    private List<Photo> photos = new ArrayList<>();

    // ===================== HELPER METHODS =====================

    /**
     * Get photos count
     */
    public int getPhotosCount() {
        return photos.size();
    }

    /**
     * Check if album has photos
     */
    public boolean hasPhotos() {
        return !photos.isEmpty();
    }

    /**
     * Get first photo URL as cover image (if no explicit cover set)
     */
    public String getEffectiveCoverImageUrl() {
        if (coverImageUrl != null && !coverImageUrl.isEmpty()) {
            return coverImageUrl;
        }
        return photos.isEmpty() ? null : photos.get(0).getUrl();
    }

    /**
     * Get ordered photo URLs (for backward compatibility)
     * @deprecated Use getPhotos() instead for full photo metadata
     */
    @Deprecated
    public List<String> getImageUrls() {
        return photos.stream()
                .sorted((p1, p2) -> Integer.compare(p1.getOrderIndex(), p2.getOrderIndex()))
                .map(Photo::getUrl)
                .toList();
    }

    /**
     * Add photo to album
     */
    public void addPhoto(Photo photo) {
        photo.setAlbum(this);
        photo.setOrderIndex(photos.size());
        photos.add(photo);
    }

    /**
     * Remove photo from album
     */
    public void removePhoto(Photo photo) {
        photos.remove(photo);
        photo.setAlbum(null);
        // Reorder remaining photos
        for (int i = 0; i < photos.size(); i++) {
            photos.get(i).setOrderIndex(i);
        }
    }
}