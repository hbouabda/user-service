package com.livelikelocal.userservice.controller;

import com.livelikelocal.userservice.domain.Role;
import com.livelikelocal.userservice.dto.GuideSummaryResponse;
import com.livelikelocal.userservice.dto.availability.AvailabilityResponse;
import com.livelikelocal.userservice.dto.availability.CreateAvailabilityRequest;
import com.livelikelocal.userservice.dto.availability.UpdateAvailabilityRequest;
import com.livelikelocal.userservice.dto.guide.ExperienceWithAlbumResponse;
import com.livelikelocal.userservice.dto.guide.GuideProfileResponse;
import com.livelikelocal.userservice.dto.guide.GuideSearchResponse;
import com.livelikelocal.userservice.dto.guide.GuideWithExperiencesLightResponse;
import com.livelikelocal.userservice.dto.guide.GuideWithExperiencesResponse;
import com.livelikelocal.userservice.dto.guide.PaginatedAlbumsResponse;
import com.livelikelocal.userservice.dto.guide.PaginatedExperienceAlbumsResponse;
import com.livelikelocal.userservice.dto.guide.PhotoAlbumResponse;
import com.livelikelocal.userservice.dto.guide.UpdateGuideProfileRequest;
import com.livelikelocal.userservice.domain.PhotoAlbum;
import com.livelikelocal.userservice.exception.BadRequestException;
import com.livelikelocal.userservice.mapper.GuideMapper;
import com.livelikelocal.userservice.mapper.PhotoAlbumMapper;
import com.livelikelocal.userservice.service.ExperienceService;
import com.livelikelocal.userservice.service.GuideAvailabilityService;
import com.livelikelocal.userservice.service.GuideProfileService;
import com.livelikelocal.userservice.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/guides")
@RequiredArgsConstructor
public class GuideController {

    private final GuideProfileService guideProfileService;
    private final GuideAvailabilityService availabilityService;
    private final ExperienceService experienceService;
    private final UserService userService;
    private final GuideMapper guideMapper;
    private final PhotoAlbumMapper photoAlbumMapper;

    /**
     * GET /api/guides - Liste tous les guides (version simple)
     */
    @GetMapping
    public List<GuideSummaryResponse> listGuides() {
        return guideProfileService.findAll().stream()
                .map(guideMapper::toSummaryResponse)
                .toList();
    }

    /**
     * GET /api/guides/search - Recherche de guides avec filtres
     * Exemples:
     *   /api/guides/search?cityId=1&guideType=PRO
     *   /api/guides/search?minRating=4&skills=CULTURE,FOOD
     *   /api/guides/search?languages=fr,en&maxHourlyRate=50
     */
    @GetMapping("/search")
    public List<GuideSearchResponse> searchGuides(
            @RequestParam(value = "cityId", required = false) UUID cityId,
            @RequestParam(value = "guideType", required = false) String guideType,
            @RequestParam(value = "minRating", required = false) Double minRating,
            @RequestParam(value = "maxHourlyRate", required = false) Double maxHourlyRate,
            @RequestParam(value = "skills", required = false) List<String> skills,
            @RequestParam(value = "languages", required = false) List<String> languages
    ) {
        return guideProfileService.searchGuides(cityId, guideType, minRating, maxHourlyRate, skills, languages);
    }

    /**
     * GET /api/guides/all - Récupère les guides avec leurs expériences récentes pour la page d'accueil
     */
    @GetMapping("/all")
    public List<GuideWithExperiencesResponse> getGuidesWithRecentExperiences() {
        return experienceService.getGuidesWithRecentExperiences();
    }


    /**
     * GET /api/guides/{userId} - Récupérer le profil détaillé d'un guide avec ses expériences
     */
    @GetMapping("/{userId}")
    public GuideWithExperiencesResponse getGuideWithExperiences(@PathVariable("userId") UUID userId) {
        return experienceService.getGuideWithExperiences(userId);
    }

    /**
     * GET /api/guides/{userId}/light - Récupérer le profil d'un guide avec expériences (sans albums)
     * Version optimisée pour un chargement initial rapide
     */
    @GetMapping("/{userId}/light")
    public GuideWithExperiencesLightResponse getGuideWithExperiencesLight(@PathVariable("userId") UUID userId) {
        return experienceService.getGuideWithExperiencesLight(userId);
    }

    /**
     * GET /api/guides/{userId}/albums - Récupérer les expériences d'un guide avec leurs albums (pagination)
     * Garde l'affichage original : chaque expérience avec ses albums
     * @param userId ID de l'utilisateur guide
     * @param pageable Paramètres de pagination (page, size, sort) - appliqués aux expériences
     * @return Page d'expériences avec leurs albums et photos
     */
    @GetMapping("/{userId}/albums")
    public PaginatedExperienceAlbumsResponse getGuideExperienceAlbumsPaginated(
            @PathVariable("userId") UUID userId,
            @PageableDefault(size = 6, sort = "createdAt") Pageable pageable) {
        return experienceService.getGuideExperienceAlbumsPaginated(userId, pageable);
    }

    /**
     * GET /api/guides/{userId}/recent-experiences - Récupérer les 50 dernières expériences avec albums photos
     */
    @GetMapping("/{userId}/recent-experiences")
    public List<ExperienceWithAlbumResponse> getRecentExperiencesWithAlbums(@PathVariable("userId") UUID userId) {
        return experienceService.getRecentExperiencesWithAlbums(userId);
    }

    // ==================== GESTION EXPÉRIENCES & ALBUMS ====================

    /**
     * POST /api/guides/me/experiences/{experienceId}/albums - Créer un album pour une expérience
     */
    @PostMapping("/me/experiences/{experienceId}/albums")
    @ResponseStatus(HttpStatus.CREATED)
    public PhotoAlbumResponse createAlbumForExperience(
            Authentication auth,
            @PathVariable("experienceId") UUID experienceId,
            @RequestBody CreateAlbumForExperienceRequest request
    ) {
        UUID userId = UUID.fromString(auth.getName());
        validateUserIsGuide(userId);

        PhotoAlbum album = experienceService.createAlbumForExperience(
                experienceId, request.getTitle(), request.getDescription());
        return photoAlbumMapper.toResponse(album);
    }

    /**
     * PUT /api/guides/me/experiences/{experienceId}/albums/{albumId} - Associer album existant à expérience
     */
    @PutMapping("/me/experiences/{experienceId}/albums/{albumId}")
    public ResponseEntity<Void> linkAlbumToExperience(
            Authentication auth,
            @PathVariable("experienceId") UUID experienceId,
            @PathVariable("albumId") UUID albumId
    ) {
        UUID userId = UUID.fromString(auth.getName());
        validateUserIsGuide(userId);

        experienceService.linkAlbumToExperience(experienceId, albumId);
        return ResponseEntity.ok().build();
    }

    /**
     * DELETE /api/guides/me/albums/{albumId}/experience - Détacher album de l'expérience
     */
    @DeleteMapping("/me/albums/{albumId}/experience")
    public ResponseEntity<Void> unlinkAlbumFromExperience(
            Authentication auth,
            @PathVariable("albumId") UUID albumId
    ) {
        UUID userId = UUID.fromString(auth.getName());
        validateUserIsGuide(userId);

        experienceService.unlinkAlbumFromExperience(albumId);
        return ResponseEntity.noContent().build();
    }

    /**
     * DTO pour création d'album pour expérience
     */
    public static class CreateAlbumForExperienceRequest {
        private String title;
        private String description;

        // Getters et setters
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
    }

    /**
     * GET /api/guides/me - Récupérer mon profil guide (guide connecté)
     */
    @GetMapping("/me")
    public GuideProfileResponse getMyGuideProfile(Authentication auth) {
        UUID userId = UUID.fromString(auth.getName());
        validateUserIsGuide(userId);
        return guideProfileService.getGuideProfile(userId);
    }

    /**
     * PUT /api/guides/me - Modifier mon profil guide
     */
    @PutMapping("/me")
    public GuideProfileResponse updateMyGuideProfile(
            Authentication auth,
            @Valid @RequestBody UpdateGuideProfileRequest request
    ) {
        UUID userId = UUID.fromString(auth.getName());
        validateUserIsGuide(userId);
        return guideProfileService.updateGuideProfile(userId, request);
    }

    // ==================== DISPONIBILITES ====================

    /**
     * GET /api/guides/me/availability - Mes disponibilites (guide connecte)
     */
    @GetMapping("/me/availability")
    public List<AvailabilityResponse> getMyAvailabilities(Authentication auth) {
        UUID userId = UUID.fromString(auth.getName());
        validateUserIsGuide(userId);
        return availabilityService.getGuideAvailabilities(userId);
    }

    /**
     * POST /api/guides/me/availability - Ajouter une disponibilite
     */
    @PostMapping("/me/availability")
    @ResponseStatus(HttpStatus.CREATED)
    public AvailabilityResponse createAvailability(
            Authentication auth,
            @Valid @RequestBody CreateAvailabilityRequest request
    ) {
        UUID userId = UUID.fromString(auth.getName());
        validateUserIsGuide(userId);
        return availabilityService.createAvailability(userId, request);
    }

    /**
     * PUT /api/guides/me/availability/{id} - Modifier une disponibilite
     */
    @PutMapping("/me/availability/{availabilityId}")
    public AvailabilityResponse updateAvailability(
            Authentication auth,
            @PathVariable("availabilityId") UUID availabilityId,
            @Valid @RequestBody UpdateAvailabilityRequest request
    ) {
        UUID userId = UUID.fromString(auth.getName());
        validateUserIsGuide(userId);
        return availabilityService.updateAvailability(userId, availabilityId, request);
    }

    /**
     * DELETE /api/guides/me/availability/{id} - Supprimer une disponibilite
     */
    @DeleteMapping("/me/availability/{availabilityId}")
    public ResponseEntity<Void> deleteAvailability(
            Authentication auth,
            @PathVariable("availabilityId") UUID availabilityId
    ) {
        UUID userId = UUID.fromString(auth.getName());
        validateUserIsGuide(userId);
        availabilityService.deleteAvailability(userId, availabilityId);
        return ResponseEntity.noContent().build();
    }

    /**
     * GET /api/guides/{userId}/availability - Disponibilites d'un guide (pour touristes)
     */
    @GetMapping("/{userId}/availability")
    public List<AvailabilityResponse> getGuideAvailabilities(@PathVariable("userId") UUID userId) {
        return availabilityService.getGuideAvailabilities(userId);
    }

    /**
     * GET /api/guides/{userId}/availability/check - Verifier disponibilite pour une periode
     */
    @GetMapping("/{userId}/availability/check")
    public Map<String, Object> checkAvailability(
            @PathVariable("userId") UUID userId,
            @RequestParam("startDate") LocalDateTime startDate,
            @RequestParam("endDate") LocalDateTime endDate
    ) {
        boolean available = availabilityService.isGuideAvailable(userId, startDate, endDate);
        return Map.of(
                "guideId", userId,
                "startDate", startDate,
                "endDate", endDate,
                "available", available
        );
    }

    /**
     * Verifie que l'utilisateur est bien un guide
     */
    private void validateUserIsGuide(UUID userId) {
        userService.findById(userId)
                .filter(user -> user.getRole() == Role.AMATEUR_GUIDE || user.getRole() == Role.PRO_GUIDE)
                .orElseThrow(() -> new BadRequestException("L'utilisateur n'est pas un guide"));
    }
}
