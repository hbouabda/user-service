package com.livelikelocal.userservice.service;

import com.livelikelocal.userservice.domain.*;
import com.livelikelocal.userservice.dto.guide.GuideProfileResponse;
import com.livelikelocal.userservice.dto.guide.GuideSearchResponse;
import com.livelikelocal.userservice.dto.guide.UpdateGuideProfileRequest;
import com.livelikelocal.userservice.exception.BadRequestException;
import com.livelikelocal.userservice.exception.NotFoundException;
import com.livelikelocal.userservice.mapper.GuideMapper;
import com.livelikelocal.userservice.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class GuideProfileService {

    private final GuideProfileRepository guideProfileRepository;
    private final UserLanguageRepository userLanguageRepository;
    private final GuideSkillRepository guideSkillRepository;
    private final CityRepository cityRepository;
    private final LanguageRepository languageRepository;
    private final SkillRepository skillRepository;
    private final GuideMapper guideMapper;

    public List<GuideProfile> findAll() {
        return guideProfileRepository.findAll();
    }

    public Optional<GuideProfile> findByUserId(UUID userId) {
        return guideProfileRepository.findByUser_UserId(userId);
    }

    /**
     * Récupérer le profil détaillé d'un guide par son userId
     */
    @Transactional(readOnly = true)
    public GuideProfileResponse getGuideProfile(UUID userId) {
        GuideProfile guideProfile = guideProfileRepository.findByUserIdWithDetails(userId)
                .orElseThrow(() -> new NotFoundException("Profil guide introuvable"));

        List<UserLanguage> userLanguages = userLanguageRepository.findByUserId(userId);
        List<GuideSkill> guideSkills = guideSkillRepository.findByGuideProfileId(guideProfile.getGuideProfileId());

        return guideMapper.toProfileResponse(guideProfile, userLanguages, guideSkills);
    }

    /**
     * Mettre à jour le profil d'un guide
     */
    @Transactional
    public GuideProfileResponse updateGuideProfile(UUID userId, UpdateGuideProfileRequest request) {
        GuideProfile guideProfile = guideProfileRepository.findByUser_UserId(userId)
                .orElseThrow(() -> new NotFoundException("Profil guide introuvable"));

        // Mise à jour des champs simples
        if (request.getBio() != null) {
            guideProfile.setBio(request.getBio());
        }
        if (request.getTagline() != null) {
            guideProfile.setTagline(request.getTagline());
        }
        if (request.getShortBio() != null) {
            guideProfile.setShortBio(request.getShortBio());
        }
        if (request.getExperienceYears() != null) {
            guideProfile.setExperienceYears(request.getExperienceYears());
        }
        if (request.getToursCompleted() != null) {
            guideProfile.setToursCompleted(request.getToursCompleted());
        }
        if (request.getTypicalDuration() != null) {
            guideProfile.setTypicalDuration(request.getTypicalDuration());
        }
        if (request.getHourlyRate() != null) {
            guideProfile.setHourlyRate(request.getHourlyRate());
        }
        if (request.getDailyRate() != null) {
            guideProfile.setDailyRate(request.getDailyRate());
        }

        // Mise à jour de la ville
        if (request.getCityId() != null) {
            City city = cityRepository.findById(request.getCityId())
                    .orElseThrow(() -> new BadRequestException("Ville introuvable"));
            guideProfile.setCity(city);
        }

        guideProfileRepository.save(guideProfile);

        // Mise à jour des compétences
        if (request.getSkills() != null) {
            updateGuideSkills(guideProfile, request.getSkills());
        }

        // Mise à jour des langues
        if (request.getLanguages() != null) {
            updateUserLanguages(userId, request.getLanguages());
        }

        // Récupérer les données mises à jour
        List<UserLanguage> userLanguages = userLanguageRepository.findByUserId(userId);
        List<GuideSkill> guideSkills = guideSkillRepository.findByGuideProfileId(guideProfile.getGuideProfileId());

        return guideMapper.toProfileResponse(guideProfile, userLanguages, guideSkills);
    }

    private void updateGuideSkills(GuideProfile guideProfile, List<String> skillNames) {
        // Supprimer les anciennes compétences
        guideSkillRepository.deleteByGuideProfileId(guideProfile.getGuideProfileId());

        // Ajouter les nouvelles compétences
        for (String skillName : skillNames) {
            Skill skill = skillRepository.findByNameIgnoreCase(skillName)
                    .orElseThrow(() -> new BadRequestException("Compétence introuvable: " + skillName));

            GuideSkill guideSkill = GuideSkill.builder()
                    .guideProfileId(guideProfile.getGuideProfileId())
                    .skillId(skill.getSkillId())
                    .build();
            guideSkillRepository.save(guideSkill);
        }
    }

    private void updateUserLanguages(UUID userId, List<UpdateGuideProfileRequest.LanguageRequest> languageRequests) {
        // Supprimer les anciennes langues
        userLanguageRepository.deleteByUserId(userId);

        // Ajouter les nouvelles langues
        for (UpdateGuideProfileRequest.LanguageRequest langReq : languageRequests) {
            Language language = languageRepository.findByCode(langReq.getCode())
                    .orElseThrow(() -> new BadRequestException("Langue introuvable: " + langReq.getCode()));

            UserLanguage userLanguage = UserLanguage.builder()
                    .userId(userId)
                    .languageId(language.getLanguageId())
                    .level(langReq.getLevel())
                    .build();
            userLanguageRepository.save(userLanguage);
        }
    }

    /**
     * Rechercher des guides avec filtres
     */
    @Transactional(readOnly = true)
    public List<GuideSearchResponse> searchGuides(UUID cityId, String guideType, Double minRating,
                                                   Double maxHourlyRate, List<String> skills, List<String> languages) {
        // Recherche de base avec les filtres principaux
        List<GuideProfile> guides = guideProfileRepository.searchGuides(cityId, guideType, minRating, maxHourlyRate);

        List<GuideSearchResponse> results = new ArrayList<>();

        for (GuideProfile guide : guides) {
            List<GuideSkill> guideSkills = guideSkillRepository.findByGuideProfileId(guide.getGuideProfileId());
            List<UserLanguage> userLanguages = userLanguageRepository.findByUserId(guide.getUser().getUserId());

            // Filtrer par compétences si spécifié
            if (skills != null && !skills.isEmpty()) {
                List<String> guideSkillNames = guideSkills.stream()
                        .map(gs -> gs.getSkill().getName().toUpperCase())
                        .toList();
                boolean hasAllSkills = skills.stream()
                        .allMatch(s -> guideSkillNames.contains(s.toUpperCase()));
                if (!hasAllSkills) {
                    continue;
                }
            }

            // Filtrer par langues si spécifié
            if (languages != null && !languages.isEmpty()) {
                List<String> guideLangCodes = userLanguages.stream()
                        .map(ul -> ul.getLanguage().getCode().toLowerCase())
                        .toList();
                boolean hasAllLanguages = languages.stream()
                        .allMatch(l -> guideLangCodes.contains(l.toLowerCase()));
                if (!hasAllLanguages) {
                    continue;
                }
            }

            results.add(guideMapper.toSearchResponse(guide, guideSkills, userLanguages));
        }

        return results;
    }

    /**
     * Récupérer tous les guides avec résumé pour la liste
     */
    @Transactional(readOnly = true)
    public List<GuideSearchResponse> getAllGuidesWithDetails() {
        List<GuideProfile> guides = guideProfileRepository.findAll();
        List<GuideSearchResponse> results = new ArrayList<>();

        for (GuideProfile guide : guides) {
            List<GuideSkill> guideSkills = guideSkillRepository.findByGuideProfileId(guide.getGuideProfileId());
            List<UserLanguage> userLanguages = userLanguageRepository.findByUserId(guide.getUser().getUserId());
            results.add(guideMapper.toSearchResponse(guide, guideSkills, userLanguages));
        }

        return results;
    }
}
