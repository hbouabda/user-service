package com.livelikelocal.userservice.service;

import com.livelikelocal.userservice.dto.reference.CityResponse;
import com.livelikelocal.userservice.dto.reference.LanguageResponse;
import com.livelikelocal.userservice.dto.reference.SkillResponse;
import com.livelikelocal.userservice.exception.NotFoundException;
import com.livelikelocal.userservice.mapper.ReferenceDataMapper;
import com.livelikelocal.userservice.repository.CityRepository;
import com.livelikelocal.userservice.repository.LanguageRepository;
import com.livelikelocal.userservice.repository.SkillRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ReferenceDataService {

    private final CityRepository cityRepository;
    private final LanguageRepository languageRepository;
    private final SkillRepository skillRepository;
    private final ReferenceDataMapper mapper;

    // ==================== CITIES ====================

    @Transactional(readOnly = true)
    public List<CityResponse> getAllCities() {
        return mapper.toCityResponseList(cityRepository.findAll());
    }

    @Transactional(readOnly = true)
    public CityResponse getCityById(UUID id) {
        return cityRepository.findById(id)
                .map(mapper::toCityResponse)
                .orElseThrow(() -> new NotFoundException("Ville introuvable"));
    }

    @Transactional(readOnly = true)
    public List<CityResponse> searchCities(String query) {
        return mapper.toCityResponseList(
                cityRepository.findByCityNameContainingIgnoreCase(query)
        );
    }

    @Transactional(readOnly = true)
    public List<CityResponse> getCitiesByCountry(String country) {
        return mapper.toCityResponseList(
                cityRepository.findByCountryIgnoreCase(country)
        );
    }

    // ==================== LANGUAGES ====================

    @Transactional(readOnly = true)
    public List<LanguageResponse> getAllLanguages() {
        return mapper.toLanguageResponseList(languageRepository.findAll());
    }

    @Transactional(readOnly = true)
    public LanguageResponse getLanguageById(UUID id) {
        return languageRepository.findById(id)
                .map(mapper::toLanguageResponse)
                .orElseThrow(() -> new NotFoundException("Langue introuvable"));
    }

    @Transactional(readOnly = true)
    public LanguageResponse getLanguageByCode(String code) {
        return languageRepository.findByCode(code)
                .map(mapper::toLanguageResponse)
                .orElseThrow(() -> new NotFoundException("Langue introuvable"));
    }

    // ==================== SKILLS ====================

    @Transactional(readOnly = true)
    public List<SkillResponse> getAllSkills() {
        return mapper.toSkillResponseList(skillRepository.findAll());
    }

    @Transactional(readOnly = true)
    public SkillResponse getSkillById(UUID id) {
        return skillRepository.findById(id)
                .map(mapper::toSkillResponse)
                .orElseThrow(() -> new NotFoundException("Competence introuvable"));
    }
}