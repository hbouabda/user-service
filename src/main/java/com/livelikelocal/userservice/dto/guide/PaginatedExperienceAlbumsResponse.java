package com.livelikelocal.userservice.dto.guide;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Réponse paginée pour les expériences avec leurs albums
 * Garde l'affichage original : expérience -> albums -> photos
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaginatedExperienceAlbumsResponse {

    private List<ExperienceWithAlbumsDto> content;
    private long totalElements;
    private int totalPages;
    private int size;
    private int number;
    private boolean first;
    private boolean last;
    private boolean empty;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ExperienceWithAlbumsDto {
        // Informations de l'expérience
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

        // Albums de cette expérience
        private List<AlbumWithPhotosDto> albums;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class AlbumWithPhotosDto {
        private UUID albumId;
        private String title;
        private String description;
        private String coverImageUrl;
        private Integer orderIndex;
        private List<PhotoDto> photos;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class PhotoDto {
        private UUID photoId;
        private String imageUrl;
        private String caption;
        private Integer orderIndex;
    }
}