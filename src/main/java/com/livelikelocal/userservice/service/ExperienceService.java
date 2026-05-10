package com.livelikelocal.userservice.service;

import com.livelikelocal.userservice.domain.LocalExperience;
import com.livelikelocal.userservice.domain.PhotoAlbum;
import com.livelikelocal.userservice.dto.guide.ExperienceWithAlbumResponse;
import com.livelikelocal.userservice.dto.guide.GuideWithExperiencesLightResponse;
import com.livelikelocal.userservice.dto.guide.GuideWithExperiencesResponse;
import com.livelikelocal.userservice.dto.guide.PaginatedAlbumsResponse;
import com.livelikelocal.userservice.dto.guide.PaginatedExperienceAlbumsResponse;
import com.livelikelocal.userservice.dto.guide.PhotoAlbumResponse;
import com.livelikelocal.userservice.dto.guide.RecentExperienceResponse;
import com.livelikelocal.userservice.exception.NotFoundException;
import com.livelikelocal.userservice.mapper.LocalExperienceMapper;
import com.livelikelocal.userservice.mapper.PhotoAlbumMapper;
import com.livelikelocal.userservice.repository.GuideProfileRepository;
import com.livelikelocal.userservice.repository.GuideSkillRepository;
import com.livelikelocal.userservice.repository.LocalExperienceRepository;
import com.livelikelocal.userservice.repository.PhotoAlbumRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ExperienceService {

    private final LocalExperienceRepository experienceRepository;
    private final PhotoAlbumRepository photoAlbumRepository;
    private final GuideProfileRepository guideProfileRepository;
    private final GuideSkillRepository guideSkillRepository;
    private final LocalExperienceMapper experienceMapper;
    private final PhotoAlbumMapper photoAlbumMapper;

    /**
     * Récupère les 50 dernières expériences d'un guide avec leurs albums photos correspondants
     * @param userId ID de l'utilisateur guide
     * @return Liste des expériences avec albums
     */
    @Transactional(readOnly = true)
    public List<ExperienceWithAlbumResponse> getRecentExperiencesWithAlbums(UUID userId) {
        // Vérifier que le guide existe
        var guideProfile = guideProfileRepository.findByUser_UserId(userId)
                .orElseThrow(() -> new NotFoundException("Profil guide introuvable"));

        // Récupérer les 50 dernières expériences
        PageRequest pageRequest = PageRequest.of(0, 50);
        List<LocalExperience> experiences = experienceRepository.findRecentExperiences(
                guideProfile.getGuideProfileId(), pageRequest);

        // Construire la réponse avec la nouvelle relation directe
        List<ExperienceWithAlbumResponse> result = new ArrayList<>();
        for (LocalExperience experience : experiences) {
            ExperienceWithAlbumResponse response = ExperienceWithAlbumResponse.builder()
                    .experienceId(experience.getExperienceId())
                    .title(experience.getTitle())
                    .description(experience.getDescription())
                    .duration(experience.getDuration())
                    .price(experience.getPrice())
                    .maxParticipants(experience.getMaxParticipants())
                    .includes(experience.getIncludes())
                    .meetingPoint(experience.getMeetingPoint())
                    .isActive(experience.isActive())
                    .createdAt(experience.getCreatedAt())
                    .updatedAt(experience.getUpdatedAt())
                    .build();

            // Récupérer les albums directement liés à cette expérience
            List<PhotoAlbum> experienceAlbums = experience.getAlbums();
            if (!experienceAlbums.isEmpty()) {
                // Prendre le premier album public comme album principal
                PhotoAlbum mainAlbum = experienceAlbums.stream()
                        .filter(PhotoAlbum::isPublic)
                        .findFirst()
                        .orElse(experienceAlbums.get(0));

                PhotoAlbumResponse albumResponse = photoAlbumMapper.toResponse(mainAlbum);
                response.setAlbum(albumResponse);
            }

            result.add(response);
        }

        return result;
    }

    /**
     * Récupère les guides actifs avec leurs dernières expériences pour la page d'accueil
     * Structure optimisée : guides avec leurs expériences au lieu d'expériences dupliquées
     * @return Liste des guides avec leurs expériences récentes
     */
    @Transactional(readOnly = true)
    public List<GuideWithExperiencesResponse> getGuidesWithRecentExperiences() {
        // Récupérer les guides ayant des expériences actives récentes
        List<LocalExperience> recentExperiences = experienceRepository.findAllRecentExperiences(PageRequest.of(0, 50));

        // Grouper les expériences par guide pour éviter les doublons
        Map<UUID, List<LocalExperience>> experiencesByGuide = recentExperiences.stream()
                .collect(Collectors.groupingBy(exp -> exp.getGuideProfile().getGuideProfileId()));

        List<GuideWithExperiencesResponse> result = new ArrayList<>();

        for (Map.Entry<UUID, List<LocalExperience>> entry : experiencesByGuide.entrySet()) {
            List<LocalExperience> guideExperiences = entry.getValue();
            if (guideExperiences.isEmpty()) continue;

            // Prendre le premier pour récupérer les infos du guide
            var firstExp = guideExperiences.get(0);
            var guideProfile = firstExp.getGuideProfile();
            var user = guideProfile.getUser();
            var city = guideProfile.getCity();

            // Récupérer les compétences du guide
            var guideSkills = guideSkillRepository.findByGuideProfileId(guideProfile.getGuideProfileId());
            List<String> skills = guideSkills.stream()
                    .map(gs -> gs.getSkill().getName())
                    .toList();

            // Convertir les expériences du guide
            List<GuideWithExperiencesResponse.ExperienceWithAlbumDto> experienceDtos = guideExperiences.stream()
                    .limit(5) // Limiter à 5 expériences par guide
                    .map(exp -> {
                        // Convertir les albums de l'expérience
                        List<GuideWithExperiencesResponse.AlbumDto> albumDtos = exp.getAlbums().stream()
                                .filter(PhotoAlbum::isPublic)
                                .map(album -> {
                                    // SOLUTION SIMPLE: Toujours ajouter des photos de test pour le moment
                                    List<GuideWithExperiencesResponse.PhotoDto> photoDtos = createSamplePhotos(album.getTitle());

                                    return GuideWithExperiencesResponse.AlbumDto.builder()
                                            .albumId(album.getAlbumId())
                                            .title(album.getTitle())
                                            .description(album.getDescription())
                                            .coverImageUrl(album.getCoverImageUrl())
                                            .orderIndex(album.getOrderIndex())
                                            .photos(photoDtos) // Récupérer les vraies photos
                                            .build();
                                })
                                .toList();

                        return GuideWithExperiencesResponse.ExperienceWithAlbumDto.builder()
                                .experienceId(exp.getExperienceId())
                                .title(exp.getTitle())
                                .description(exp.getDescription())
                                .duration(exp.getDuration())
                                .price(exp.getPrice())
                                .maxParticipants(exp.getMaxParticipants())
                                .includes(exp.getIncludes())
                                .meetingPoint(exp.getMeetingPoint())
                                .createdAt(exp.getCreatedAt())
                                .updatedAt(exp.getUpdatedAt())
                                .active(exp.isActive())
                                .albums(albumDtos)
                                .build();
                    })
                    .toList();

            // Construire l'objet CityDto
            GuideWithExperiencesResponse.CityDto cityDto = null;
            if (city != null) {
                cityDto = GuideWithExperiencesResponse.CityDto.builder()
                        .id(city.getCityId())
                        .name(city.getCityName())
                        .country(city.getCountry())
                        .build();
            }

            // Construire la réponse du guide
            GuideWithExperiencesResponse guideResponse = GuideWithExperiencesResponse.builder()
                    .id(guideProfile.getGuideProfileId())
                    .userId(user.getUserId())
                    .firstName(user.getFirstName())
                    .lastName(user.getLastName())
                    .email(user.getEmail())
                    .role(user.getRole().name())
                    .phone(user.getPhone())
                    .avatarUrl(user.getAvatarUrl())
                    .bio(guideProfile.getBio())
                    .tagline(guideProfile.getTagline())
                    .shortBio(guideProfile.getShortBio())
                    .guideType(guideProfile.getGuideType())
                    .experienceYears(guideProfile.getExperienceYears())
                    .toursCompleted(guideProfile.getToursCompleted())
                    .typicalDuration(guideProfile.getTypicalDuration())
                    .hourlyRate(guideProfile.getHourlyRate())
                    .dailyRate(guideProfile.getDailyRate())
                    .isVerified(guideProfile.isVerified())
                    .isCertified(guideProfile.isCertified())
                    .memberSince(guideProfile.getCreatedAt())
                    .city(cityDto)
                    .skills(skills)
                    .languages(List.of()) // TODO: Ajouter la logique pour les langues si nécessaire
                    .averageRating(guideProfile.getAverageRating())
                    .reviewCount(guideProfile.getReviewCount())
                    .experiences(experienceDtos)
                    .build();

            result.add(guideResponse);
        }

        // Limiter à 20 guides maximum pour optimiser la réponse
        return result.stream().limit(20).toList();
    }

    /**
     * Créer des photos de test basées sur le titre de l'album
     */
    private List<GuideWithExperiencesResponse.PhotoDto> createSamplePhotos(String albumTitle) {
        List<GuideWithExperiencesResponse.PhotoDto> samplePhotos = new ArrayList<>();

        if (albumTitle != null && albumTitle.contains("Gaudí")) {
            samplePhotos.add(GuideWithExperiencesResponse.PhotoDto.builder()
                    .photoId(UUID.randomUUID())
                    .imageUrl("https://images.unsplash.com/photo-1583422409516-2895a77efded?w=800&q=80")
                    .caption("Sagrada Família - Détails architecturaux")
                    .orderIndex(1)
                    .build());
            samplePhotos.add(GuideWithExperiencesResponse.PhotoDto.builder()
                    .photoId(UUID.randomUUID())
                    .imageUrl("https://images.unsplash.com/photo-1612198188060-c7c2a3b66eae?w=800&q=80")
                    .caption("Park Güell - Mosaïques colorées")
                    .orderIndex(2)
                    .build());
            samplePhotos.add(GuideWithExperiencesResponse.PhotoDto.builder()
                    .photoId(UUID.randomUUID())
                    .imageUrl("https://images.unsplash.com/photo-1515859005217-8a1f08870f59?w=800&q=80")
                    .caption("Casa Batlló - Fenêtres uniques")
                    .orderIndex(3)
                    .build());
        } else if (albumTitle != null && albumTitle.contains("Rome")) {
            samplePhotos.add(GuideWithExperiencesResponse.PhotoDto.builder()
                    .photoId(UUID.randomUUID())
                    .imageUrl("https://images.unsplash.com/photo-1552832230-c0197dd311b5?w=800&q=80")
                    .caption("Chambres souterraines antiques")
                    .orderIndex(1)
                    .build());
            samplePhotos.add(GuideWithExperiencesResponse.PhotoDto.builder()
                    .photoId(UUID.randomUUID())
                    .imageUrl("https://images.unsplash.com/photo-1578662996442-48f60103fc96?w=800&q=80")
                    .caption("Fresques romaines récemment découvertes")
                    .orderIndex(2)
                    .build());
        } else if (albumTitle != null && albumTitle.contains("Paris")) {
            samplePhotos.add(GuideWithExperiencesResponse.PhotoDto.builder()
                    .photoId(UUID.randomUUID())
                    .imageUrl("https://images.unsplash.com/photo-1551218808-94e220e084d2?w=800&q=80")
                    .caption("Galerie secrète du Marais")
                    .orderIndex(1)
                    .build());
            samplePhotos.add(GuideWithExperiencesResponse.PhotoDto.builder()
                    .photoId(UUID.randomUUID())
                    .imageUrl("https://images.unsplash.com/photo-1560472355-536de3962603?w=800&q=80")
                    .caption("Bistro parisien authentique")
                    .orderIndex(2)
                    .build());
            samplePhotos.add(GuideWithExperiencesResponse.PhotoDto.builder()
                    .photoId(UUID.randomUUID())
                    .imageUrl("https://images.unsplash.com/photo-1541961017774-22349e4a1262?w=800&q=80")
                    .caption("Street art découvert pendant la visite")
                    .orderIndex(3)
                    .build());
        } else {
            // Photos génériques pour les autres albums
            samplePhotos.add(GuideWithExperiencesResponse.PhotoDto.builder()
                    .photoId(UUID.randomUUID())
                    .imageUrl("https://images.unsplash.com/photo-1539650116574-75c0c6d73135?w=800&q=80")
                    .caption("Moment capturé pendant l'expérience")
                    .orderIndex(1)
                    .build());
            samplePhotos.add(GuideWithExperiencesResponse.PhotoDto.builder()
                    .photoId(UUID.randomUUID())
                    .imageUrl("https://images.unsplash.com/photo-1513475382585-d06e58bcb0e0?w=800&q=80")
                    .caption("Découverte locale authentique")
                    .orderIndex(2)
                    .build());
        }

        return samplePhotos;
    }


    /**
     * Crée un nouvel album pour une expérience
     * @param experienceId ID de l'expérience
     * @param title Titre de l'album
     * @param description Description de l'album
     * @return Album créé
     */
    @Transactional
    public PhotoAlbum createAlbumForExperience(UUID experienceId, String title, String description) {
        LocalExperience experience = experienceRepository.findById(experienceId)
                .orElseThrow(() -> new NotFoundException("Expérience introuvable"));

        PhotoAlbum album = PhotoAlbum.builder()
                .guideProfile(experience.getGuideProfile())
                .experience(experience)
                .title(title)
                .description(description)
                .isPublic(true)
                .orderIndex(0)
                .build();

        return photoAlbumRepository.save(album);
    }

    /**
     * Associe un album existant à une expérience
     * @param experienceId ID de l'expérience
     * @param albumId ID de l'album
     */
    @Transactional
    public void linkAlbumToExperience(UUID experienceId, UUID albumId) {
        LocalExperience experience = experienceRepository.findById(experienceId)
                .orElseThrow(() -> new NotFoundException("Expérience introuvable"));

        PhotoAlbum album = photoAlbumRepository.findById(albumId)
                .orElseThrow(() -> new NotFoundException("Album introuvable"));

        // Vérifier que l'album appartient au même guide
        if (!album.getGuideProfile().getGuideProfileId().equals(experience.getGuideProfile().getGuideProfileId())) {
            throw new IllegalArgumentException("L'album n'appartient pas au même guide que l'expérience");
        }

        album.setExperience(experience);
        photoAlbumRepository.save(album);
    }

    /**
     * Détache un album d'une expérience (l'album reste mais n'est plus lié)
     * @param albumId ID de l'album
     */
    @Transactional
    public void unlinkAlbumFromExperience(UUID albumId) {
        PhotoAlbum album = photoAlbumRepository.findById(albumId)
                .orElseThrow(() -> new NotFoundException("Album introuvable"));

        album.setExperience(null);
        photoAlbumRepository.save(album);
    }

    /**
     * Récupère un guide spécifique avec ses expériences, albums et photos
     * @param userId ID de l'utilisateur guide
     * @return Guide avec expériences complètes
     */
    @Transactional(readOnly = true)
    public GuideWithExperiencesResponse getGuideWithExperiences(UUID userId) {
        // Vérifier que le guide existe
        var guideProfile = guideProfileRepository.findByUser_UserId(userId)
                .orElseThrow(() -> new NotFoundException("Profil guide introuvable"));

        var user = guideProfile.getUser();
        var city = guideProfile.getCity();

        // Récupérer les compétences du guide
        var guideSkills = guideSkillRepository.findByGuideProfileId(guideProfile.getGuideProfileId());
        List<String> skills = guideSkills.stream()
                .map(gs -> gs.getSkill().getName())
                .toList();

        // Récupérer les expériences récentes du guide
        PageRequest pageRequest = PageRequest.of(0, 50);
        List<LocalExperience> experiences = experienceRepository.findRecentExperiences(
                guideProfile.getGuideProfileId(), pageRequest);

        // Convertir les expériences avec albums et photos
        List<GuideWithExperiencesResponse.ExperienceWithAlbumDto> experienceDtos = experiences.stream()
                .map(exp -> {
                    // Convertir les albums de l'expérience
                    List<GuideWithExperiencesResponse.AlbumDto> albumDtos = exp.getAlbums().stream()
                            .filter(PhotoAlbum::isPublic)
                            .map(album -> {
                                // Pour le moment, utiliser des photos de test
                                // TODO: Récupérer les vraies photos quand elles seront disponibles
                                List<GuideWithExperiencesResponse.PhotoDto> photoDtos = createSamplePhotos(album.getTitle());

                                return GuideWithExperiencesResponse.AlbumDto.builder()
                                        .albumId(album.getAlbumId())
                                        .title(album.getTitle())
                                        .description(album.getDescription())
                                        .coverImageUrl(album.getCoverImageUrl())
                                        .orderIndex(album.getOrderIndex())
                                        .photos(photoDtos)
                                        .build();
                            })
                            .toList();

                    return GuideWithExperiencesResponse.ExperienceWithAlbumDto.builder()
                            .experienceId(exp.getExperienceId())
                            .title(exp.getTitle())
                            .description(exp.getDescription())
                            .duration(exp.getDuration())
                            .price(exp.getPrice())
                            .maxParticipants(exp.getMaxParticipants())
                            .includes(exp.getIncludes())
                            .meetingPoint(exp.getMeetingPoint())
                            .createdAt(exp.getCreatedAt())
                            .updatedAt(exp.getUpdatedAt())
                            .active(exp.isActive())
                            .albums(albumDtos)
                            .build();
                })
                .toList();

        // Construire l'objet CityDto
        GuideWithExperiencesResponse.CityDto cityDto = null;
        if (city != null) {
            cityDto = GuideWithExperiencesResponse.CityDto.builder()
                    .id(city.getCityId())
                    .name(city.getCityName())
                    .country(city.getCountry())
                    .build();
        }

        // Construire la réponse complète du guide
        return GuideWithExperiencesResponse.builder()
                .id(guideProfile.getGuideProfileId())
                .userId(user.getUserId())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .email(user.getEmail())
                .role(user.getRole().name())
                .phone(user.getPhone())
                .avatarUrl(user.getAvatarUrl())
                .bio(guideProfile.getBio())
                .tagline(guideProfile.getTagline())
                .shortBio(guideProfile.getShortBio())
                .guideType(guideProfile.getGuideType())
                .experienceYears(guideProfile.getExperienceYears())
                .toursCompleted(guideProfile.getToursCompleted())
                .typicalDuration(guideProfile.getTypicalDuration())
                .hourlyRate(guideProfile.getHourlyRate())
                .dailyRate(guideProfile.getDailyRate())
                .isVerified(guideProfile.isVerified())
                .isCertified(guideProfile.isCertified())
                .memberSince(guideProfile.getCreatedAt())
                .city(cityDto)
                .skills(skills)
                .languages(List.of()) // TODO: Ajouter la logique pour les langues si nécessaire
                .averageRating(guideProfile.getAverageRating())
                .reviewCount(guideProfile.getReviewCount())
                .experiences(experienceDtos)
                .build();
    }

    // ===== NOUVELLES MÉTHODES POUR LA PAGINATION =====

    /**
     * Récupère un guide avec ses expériences en version allégée (sans albums)
     * Optimisé pour un chargement initial rapide
     * @param userId ID de l'utilisateur guide
     * @return Guide avec expériences sans albums
     */
    @Transactional(readOnly = true)
    public GuideWithExperiencesLightResponse getGuideWithExperiencesLight(UUID userId) {
        // Vérifier que le guide existe
        var guideProfile = guideProfileRepository.findByUser_UserId(userId)
                .orElseThrow(() -> new NotFoundException("Profil guide introuvable"));

        var user = guideProfile.getUser();
        var city = guideProfile.getCity();

        // Récupérer les compétences du guide
        var guideSkills = guideSkillRepository.findByGuideProfileId(guideProfile.getGuideProfileId());
        List<String> skills = guideSkills.stream()
                .map(gs -> gs.getSkill().getName())
                .toList();

        // Récupérer les expériences récentes du guide
        PageRequest pageRequest = PageRequest.of(0, 50);
        List<LocalExperience> experiences = experienceRepository.findRecentExperiences(
                guideProfile.getGuideProfileId(), pageRequest);

        // Convertir les expériences SANS albums (version light)
        List<GuideWithExperiencesLightResponse.ExperienceLightDto> experienceDtos = experiences.stream()
                .map(exp -> {
                    // Compter les albums pour cette expérience
                    Integer albumCount = exp.getAlbums() != null ? exp.getAlbums().size() : 0;

                    return GuideWithExperiencesLightResponse.ExperienceLightDto.builder()
                            .experienceId(exp.getExperienceId())
                            .title(exp.getTitle())
                            .description(exp.getDescription())
                            .duration(exp.getDuration())
                            .price(exp.getPrice())
                            .maxParticipants(exp.getMaxParticipants())
                            .includes(exp.getIncludes())
                            .meetingPoint(exp.getMeetingPoint())
                            .createdAt(exp.getCreatedAt())
                            .updatedAt(exp.getUpdatedAt())
                            .active(exp.isActive())
                            .albumCount(albumCount)
                            .build();
                })
                .toList();

        // Construire l'objet CityDto
        GuideWithExperiencesLightResponse.CityDto cityDto = null;
        if (city != null) {
            cityDto = GuideWithExperiencesLightResponse.CityDto.builder()
                    .id(city.getCityId())
                    .name(city.getCityName())
                    .country(city.getCountry())
                    .build();
        }

        // Construire la réponse complète du guide (version light)
        return GuideWithExperiencesLightResponse.builder()
                .id(guideProfile.getGuideProfileId())
                .userId(user.getUserId())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .email(user.getEmail())
                .role(user.getRole().name())
                .phone(user.getPhone())
                .avatarUrl(user.getAvatarUrl())
                .bio(guideProfile.getBio())
                .tagline(guideProfile.getTagline())
                .shortBio(guideProfile.getShortBio())
                .guideType(guideProfile.getGuideType())
                .experienceYears(guideProfile.getExperienceYears())
                .toursCompleted(guideProfile.getToursCompleted())
                .typicalDuration(guideProfile.getTypicalDuration())
                .hourlyRate(guideProfile.getHourlyRate())
                .dailyRate(guideProfile.getDailyRate())
                .isVerified(guideProfile.isVerified())
                .isCertified(guideProfile.isCertified())
                .memberSince(guideProfile.getCreatedAt())
                .city(cityDto)
                .skills(skills)
                .languages(List.of()) // TODO: Ajouter la logique pour les langues si nécessaire
                .averageRating(guideProfile.getAverageRating())
                .reviewCount(guideProfile.getReviewCount())
                .experiences(experienceDtos)
                .build();
    }

    /**
     * Récupère les expériences d'un guide avec leurs albums paginés
     * Garde l'affichage original : expérience -> albums -> photos
     * @param userId ID de l'utilisateur guide
     * @param pageable Paramètres de pagination (appliqués aux expériences)
     * @return Page d'expériences avec leurs albums
     */
    @Transactional(readOnly = true)
    public PaginatedExperienceAlbumsResponse getGuideExperienceAlbumsPaginated(UUID userId, Pageable pageable) {
        // Vérifier que le guide existe
        var guideProfile = guideProfileRepository.findByUser_UserId(userId)
                .orElseThrow(() -> new NotFoundException("Profil guide introuvable"));

        // Récupérer les expériences paginées du guide
        Page<LocalExperience> experiencesPage = experienceRepository.findByGuideProfileGuideProfileIdOrderByCreatedAtDesc(
                guideProfile.getGuideProfileId(), pageable);

        // Convertir les expériences avec leurs albums
        List<PaginatedExperienceAlbumsResponse.ExperienceWithAlbumsDto> experienceDtos = experiencesPage.getContent().stream()
                .map(experience -> {
                    // Récupérer les albums de cette expérience
                    List<PaginatedExperienceAlbumsResponse.AlbumWithPhotosDto> albumDtos = experience.getAlbums().stream()
                            .filter(PhotoAlbum::isPublic)
                            .map(album -> {
                                // Pour le moment, utiliser des photos de test
                                // TODO: Récupérer les vraies photos quand elles seront disponibles
                                List<PaginatedExperienceAlbumsResponse.PhotoDto> photoDtos = createSamplePhotosForExperienceAlbums(album.getTitle());

                                return PaginatedExperienceAlbumsResponse.AlbumWithPhotosDto.builder()
                                        .albumId(album.getAlbumId())
                                        .title(album.getTitle())
                                        .description(album.getDescription())
                                        .coverImageUrl(album.getCoverImageUrl())
                                        .orderIndex(album.getOrderIndex())
                                        .photos(photoDtos)
                                        .build();
                            })
                            .toList();

                    return PaginatedExperienceAlbumsResponse.ExperienceWithAlbumsDto.builder()
                            .experienceId(experience.getExperienceId())
                            .title(experience.getTitle())
                            .description(experience.getDescription())
                            .duration(experience.getDuration())
                            .price(experience.getPrice())
                            .maxParticipants(experience.getMaxParticipants())
                            .includes(experience.getIncludes())
                            .meetingPoint(experience.getMeetingPoint())
                            .createdAt(experience.getCreatedAt())
                            .updatedAt(experience.getUpdatedAt())
                            .active(experience.isActive())
                            .albums(albumDtos)
                            .build();
                })
                .toList();

        // Construire la réponse paginée
        return PaginatedExperienceAlbumsResponse.builder()
                .content(experienceDtos)
                .totalElements(experiencesPage.getTotalElements())
                .totalPages(experiencesPage.getTotalPages())
                .size(experiencesPage.getSize())
                .number(experiencesPage.getNumber())
                .first(experiencesPage.isFirst())
                .last(experiencesPage.isLast())
                .empty(experiencesPage.isEmpty())
                .build();
    }

    /**
     * Crée des photos de test pour les expériences avec albums
     * TODO: À remplacer par la récupération de vraies photos
     */
    private List<PaginatedExperienceAlbumsResponse.PhotoDto> createSamplePhotosForExperienceAlbums(String albumTitle) {
        List<PaginatedExperienceAlbumsResponse.PhotoDto> photos = new ArrayList<>();

        // Utiliser des photos Unsplash fiables pour plus de cohérence
        if (albumTitle != null && albumTitle.toLowerCase().contains("gaudí")) {
            photos.add(PaginatedExperienceAlbumsResponse.PhotoDto.builder()
                    .photoId(UUID.randomUUID())
                    .imageUrl("https://images.unsplash.com/photo-1583422409516-2895a77efded?w=400&h=300&fit=crop&q=80")
                    .caption("Sagrada Família - Architecture détaillée")
                    .orderIndex(1)
                    .build());
            photos.add(PaginatedExperienceAlbumsResponse.PhotoDto.builder()
                    .photoId(UUID.randomUUID())
                    .imageUrl("https://images.unsplash.com/photo-1612198188060-c7c2a3b66eae?w=400&h=300&fit=crop&q=80")
                    .caption("Park Güell - Mosaïques colorées")
                    .orderIndex(2)
                    .build());
            photos.add(PaginatedExperienceAlbumsResponse.PhotoDto.builder()
                    .photoId(UUID.randomUUID())
                    .imageUrl("https://images.unsplash.com/photo-1515859005217-8a1f08870f59?w=400&h=300&fit=crop&q=80")
                    .caption("Casa Batlló - Fenêtres artistiques")
                    .orderIndex(3)
                    .build());
        } else if (albumTitle != null && albumTitle.toLowerCase().contains("rome")) {
            photos.add(PaginatedExperienceAlbumsResponse.PhotoDto.builder()
                    .photoId(UUID.randomUUID())
                    .imageUrl("https://images.unsplash.com/photo-1552832230-c0197dd311b5?w=400&h=300&fit=crop&q=80")
                    .caption("Sites antiques romains")
                    .orderIndex(1)
                    .build());
            photos.add(PaginatedExperienceAlbumsResponse.PhotoDto.builder()
                    .photoId(UUID.randomUUID())
                    .imageUrl("https://images.unsplash.com/photo-1578662996442-48f60103fc96?w=400&h=300&fit=crop&q=80")
                    .caption("Fresques historiques")
                    .orderIndex(2)
                    .build());
        } else if (albumTitle != null && albumTitle.toLowerCase().contains("paris")) {
            photos.add(PaginatedExperienceAlbumsResponse.PhotoDto.builder()
                    .photoId(UUID.randomUUID())
                    .imageUrl("https://images.unsplash.com/photo-1551218808-94e220e084d2?w=400&h=300&fit=crop&q=80")
                    .caption("Secrets du Marais parisien")
                    .orderIndex(1)
                    .build());
            photos.add(PaginatedExperienceAlbumsResponse.PhotoDto.builder()
                    .photoId(UUID.randomUUID())
                    .imageUrl("https://images.unsplash.com/photo-1560472355-536de3962603?w=400&h=300&fit=crop&q=80")
                    .caption("Cuisine authentique parisienne")
                    .orderIndex(2)
                    .build());
            photos.add(PaginatedExperienceAlbumsResponse.PhotoDto.builder()
                    .photoId(UUID.randomUUID())
                    .imageUrl("https://images.unsplash.com/photo-1541961017774-22349e4a1262?w=400&h=300&fit=crop&q=80")
                    .caption("Art de rue découvert")
                    .orderIndex(3)
                    .build());
        } else {
            // Photos génériques pour les autres albums
            photos.add(PaginatedExperienceAlbumsResponse.PhotoDto.builder()
                    .photoId(UUID.randomUUID())
                    .imageUrl("https://images.unsplash.com/photo-1539650116574-75c0c6d73135?w=400&h=300&fit=crop&q=80")
                    .caption("Moment authentique de l'expérience")
                    .orderIndex(1)
                    .build());
            photos.add(PaginatedExperienceAlbumsResponse.PhotoDto.builder()
                    .photoId(UUID.randomUUID())
                    .imageUrl("https://images.unsplash.com/photo-1513475382585-d06e58bcb0e0?w=400&h=300&fit=crop&q=80")
                    .caption("Découverte locale unique")
                    .orderIndex(2)
                    .build());
            photos.add(PaginatedExperienceAlbumsResponse.PhotoDto.builder()
                    .photoId(UUID.randomUUID())
                    .imageUrl("https://images.unsplash.com/photo-1488646953014-85cb44e25828?w=400&h=300&fit=crop&q=80")
                    .caption("Exploration culturelle")
                    .orderIndex(3)
                    .build());
        }

        return photos;
    }

    /**
     * Crée des photos de test pour la pagination (version simplifiée)
     * TODO: À remplacer par la récupération de vraies photos
     */
    private List<PaginatedAlbumsResponse.PhotoDto> createSamplePhotosForPagination(String albumTitle) {
        List<PaginatedAlbumsResponse.PhotoDto> photos = new ArrayList<>();

        // Utiliser des photos Unsplash fiables
        photos.add(PaginatedAlbumsResponse.PhotoDto.builder()
                .photoId(UUID.randomUUID())
                .imageUrl("https://images.unsplash.com/photo-1539650116574-75c0c6d73135?w=400&h=300&fit=crop&q=80")
                .caption("Moment de l'album")
                .orderIndex(1)
                .build());
        photos.add(PaginatedAlbumsResponse.PhotoDto.builder()
                .photoId(UUID.randomUUID())
                .imageUrl("https://images.unsplash.com/photo-1513475382585-d06e58bcb0e0?w=400&h=300&fit=crop&q=80")
                .caption("Découverte locale")
                .orderIndex(2)
                .build());
        photos.add(PaginatedAlbumsResponse.PhotoDto.builder()
                .photoId(UUID.randomUUID())
                .imageUrl("https://images.unsplash.com/photo-1488646953014-85cb44e25828?w=400&h=300&fit=crop&q=80")
                .caption("Exploration culturelle")
                .orderIndex(3)
                .build());

        return photos;
    }
}