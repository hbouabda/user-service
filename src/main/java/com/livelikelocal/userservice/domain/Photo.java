package com.livelikelocal.userservice.domain;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "photo")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Photo {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "photo_id", columnDefinition = "uuid")
    private UUID photoId;

    @ManyToOne(optional = false)
    @JoinColumn(name = "album_id", nullable = false)
    private PhotoAlbum album;

    @Column(name = "url", nullable = false, length = 500)
    private String url;

    @Column(name = "title", length = 200)
    private String title;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "order_index")
    @Builder.Default
    private Integer orderIndex = 0;

    @Column(name = "file_size")
    private Long fileSize;

    @Column(name = "width")
    private Integer width;

    @Column(name = "height")
    private Integer height;

    @Column(name = "mime_type", length = 100)
    private String mimeType;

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

    // ===================== HELPER METHODS =====================

    /**
     * Get formatted file size (e.g., "2.5 MB")
     */
    public String getFormattedFileSize() {
        if (fileSize == null) return "Taille inconnue";

        long size = fileSize;
        if (size < 1024) return size + " B";
        if (size < 1024 * 1024) return String.format("%.1f KB", size / 1024.0);
        if (size < 1024 * 1024 * 1024) return String.format("%.1f MB", size / (1024.0 * 1024.0));
        return String.format("%.1f GB", size / (1024.0 * 1024.0 * 1024.0));
    }

    /**
     * Get image dimensions as string (e.g., "1920x1080")
     */
    public String getDimensions() {
        if (width == null || height == null) return "Dimensions inconnues";
        return width + "x" + height;
    }

    /**
     * Check if image is landscape orientation
     */
    public boolean isLandscape() {
        return width != null && height != null && width > height;
    }

    /**
     * Check if image is portrait orientation
     */
    public boolean isPortrait() {
        return width != null && height != null && height > width;
    }

    /**
     * Get aspect ratio
     */
    public double getAspectRatio() {
        if (width == null || height == null || height == 0) return 1.0;
        return (double) width / height;
    }
}