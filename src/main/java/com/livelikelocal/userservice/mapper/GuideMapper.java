package com.livelikelocal.userservice.mapper;

import com.livelikelocal.userservice.domain.*;
import com.livelikelocal.userservice.dto.GuideSummaryResponse;
import com.livelikelocal.userservice.dto.guide.GuideProfileResponse;
import com.livelikelocal.userservice.dto.guide.GuideSearchResponse;
import com.livelikelocal.userservice.dto.guide.LocalExperienceResponse;
import com.livelikelocal.userservice.dto.guide.PhotoAlbumResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.List;

@Mapper(componentModel = "spring", uses = {UserMapper.class, CityMapper.class, LocalExperienceMapper.class, PhotoAlbumMapper.class})
public interface GuideMapper {

    @Mapping(target = "userId", source = "user.userId")
    @Mapping(target = "firstName", source = "user.firstName")
    @Mapping(target = "lastName", source = "user.lastName")
    GuideSummaryResponse toSummaryResponse(GuideProfile guideProfile);

    @Mapping(target = "userId", source = "guideProfile.user.userId")
    @Mapping(target = "firstName", source = "guideProfile.user.firstName")
    @Mapping(target = "lastName", source = "guideProfile.user.lastName")
    @Mapping(target = "avatarUrl", source = "guideProfile.user.avatarUrl")
    @Mapping(target = "memberSince", source = "guideProfile.user.createdAt")
    @Mapping(target = "city", source = "guideProfile.city", qualifiedByName = "toCityDto")
    @Mapping(target = "languages", source = "userLanguages")
    @Mapping(target = "skills", source = "guideSkills", qualifiedByName = "skillsToStringList")
    @Mapping(target = "guideType", source = "guideProfile.guideType")
    @Mapping(target = "bio", source = "guideProfile.bio")
    @Mapping(target = "tagline", source = "guideProfile.tagline")
    @Mapping(target = "shortBio", source = "guideProfile.shortBio")
    @Mapping(target = "experienceYears", source = "guideProfile.experienceYears")
    @Mapping(target = "toursCompleted", source = "guideProfile.toursCompleted")
    @Mapping(target = "typicalDuration", source = "guideProfile.typicalDuration")
    @Mapping(target = "hourlyRate", source = "guideProfile.hourlyRate")
    @Mapping(target = "dailyRate", source = "guideProfile.dailyRate")
    @Mapping(target = "averageRating", source = "guideProfile.averageRating")
    @Mapping(target = "reviewCount", source = "guideProfile.reviewCount")
    @Mapping(target = "isVerified", source = "guideProfile.verified")
    @Mapping(target = "isCertified", source = "guideProfile.certified")
    GuideProfileResponse toProfileResponse(GuideProfile guideProfile, List<UserLanguage> userLanguages, List<GuideSkill> guideSkills);

    @Named("toCityDto")
    default GuideProfileResponse.CityDto toCityDto(City city) {
        if (city == null) {
            return null;
        }
        return GuideProfileResponse.CityDto.builder()
                .id(city.getCityId())
                .name(city.getCityName())
                .country(city.getCountry())
                .build();
    }

    default List<GuideProfileResponse.LanguageDto> mapLanguages(List<UserLanguage> userLanguages) {
        if (userLanguages == null) {
            return List.of();
        }
        return userLanguages.stream()
                .map(ul -> GuideProfileResponse.LanguageDto.builder()
                        .code(ul.getLanguage().getCode())
                        .name(ul.getLanguage().getName())
                        .level(ul.getLevel())
                        .build())
                .toList();
    }

    @Named("skillsToStringList")
    default List<String> skillsToStringList(List<GuideSkill> guideSkills) {
        if (guideSkills == null) {
            return List.of();
        }
        return guideSkills.stream()
                .map(gs -> gs.getSkill().getName())
                .toList();
    }

    // Identifiants
    @Mapping(target = "id", source = "guideProfile.guideProfileId")
    @Mapping(target = "userId", source = "guideProfile.user.userId")
    @Mapping(target = "user", source = "guideProfile.user")

    // Informations de base (depuis User)
    @Mapping(target = "firstName", source = "guideProfile.user.firstName")
    @Mapping(target = "lastName", source = "guideProfile.user.lastName")
    @Mapping(target = "email", source = "guideProfile.user.email")
    @Mapping(target = "avatarUrl", source = "guideProfile.user.avatarUrl")

    // Informations guide (depuis GuideProfile)
    @Mapping(target = "bio", source = "guideProfile.bio")
    @Mapping(target = "description", source = "guideProfile.bio") // alias
    @Mapping(target = "tagline", source = "guideProfile.tagline")
    @Mapping(target = "shortBio", source = "guideProfile.shortBio")
    @Mapping(target = "guideType", source = "guideProfile.guideType")

    // Expérience et performance
    @Mapping(target = "experience", source = "guideProfile.experienceYears") // alias
    @Mapping(target = "experienceYears", source = "guideProfile.experienceYears")
    @Mapping(target = "toursCompleted", source = "guideProfile.toursCompleted")
    @Mapping(target = "typicalDuration", source = "guideProfile.typicalDuration")

    // Tarification
    @Mapping(target = "hourlyRate", source = "guideProfile.hourlyRate")
    @Mapping(target = "dailyRate", source = "guideProfile.dailyRate")
    @Mapping(target = "currency", source = "guideProfile.currency")

    // Évaluations
    @Mapping(target = "rating", source = "guideProfile.averageRating") // alias
    @Mapping(target = "averageRating", source = "guideProfile.averageRating")
    @Mapping(target = "reviewCount", source = "guideProfile.reviewCount")

    // Certifications
    @Mapping(target = "verified", source = "guideProfile.verified") // alias
    @Mapping(target = "certified", source = "guideProfile.certified") // alias
    @Mapping(target = "isVerified", source = "guideProfile.verified")
    @Mapping(target = "isCertified", source = "guideProfile.certified")

    // Localisation
    @Mapping(target = "city", source = "guideProfile.city")
    @Mapping(target = "cityId", source = "guideProfile.city.cityId")
    @Mapping(target = "cityName", source = "guideProfile.city.cityName")
    @Mapping(target = "country", source = "guideProfile.city.country")

    // Hébergement
    @Mapping(target = "offersHosting", source = "guideProfile.offersHosting")
    @Mapping(target = "hostingPrice", source = "guideProfile.hostingPrice")
    @Mapping(target = "hostingDescription", source = "guideProfile.hostingDescription")

    // Collections
    @Mapping(target = "languages", source = "userLanguages", qualifiedByName = "languagesToStringList")
    @Mapping(target = "skills", source = "guideSkills", qualifiedByName = "skillsToStringList")
    @Mapping(target = "experiences", source = "guideProfile.experiences")
    @Mapping(target = "albums", source = "guideProfile.albums")

    // Métadonnées
    @Mapping(target = "createdAt", source = "guideProfile.createdAt")
    @Mapping(target = "updatedAt", source = "guideProfile.updatedAt")

    // Champ côté client (ne vient pas du backend)
    @Mapping(target = "isFavorite", constant = "false")
    GuideSearchResponse toSearchResponse(GuideProfile guideProfile, List<GuideSkill> guideSkills, List<UserLanguage> userLanguages);

    @Named("languagesToStringList")
    default List<String> languagesToStringList(List<UserLanguage> userLanguages) {
        if (userLanguages == null) {
            return List.of();
        }
        return userLanguages.stream()
                .map(ul -> ul.getLanguage().getCode())
                .toList();
    }
}