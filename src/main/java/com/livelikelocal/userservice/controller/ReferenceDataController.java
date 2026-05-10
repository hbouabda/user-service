package com.livelikelocal.userservice.controller;

import com.livelikelocal.userservice.dto.reference.CityResponse;
import com.livelikelocal.userservice.dto.reference.LanguageResponse;
import com.livelikelocal.userservice.dto.reference.SkillResponse;
import com.livelikelocal.userservice.service.ReferenceDataService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ReferenceDataController {

    private final ReferenceDataService referenceDataService;

    // ==================== CITIES ====================

    /**
     * GET /api/cities - Liste toutes les villes
     */
    @GetMapping("/cities")
    public List<CityResponse> getAllCities() {
        return referenceDataService.getAllCities();
    }

    /**
     * GET /api/cities/{id} - Details d'une ville
     */
    @GetMapping("/cities/{id}")
    public CityResponse getCityById(@PathVariable("id") UUID id) {
        return referenceDataService.getCityById(id);
    }

    /**
     * GET /api/cities/search?q=Par - Recherche de villes (autocomplete)
     */
    @GetMapping("/cities/search")
    public List<CityResponse> searchCities(@RequestParam("q") String query) {
        return referenceDataService.searchCities(query);
    }

    /**
     * GET /api/cities/country/{country} - Villes par pays
     */
    @GetMapping("/cities/country/{country}")
    public List<CityResponse> getCitiesByCountry(@PathVariable("country") String country) {
        return referenceDataService.getCitiesByCountry(country);
    }

    // ==================== LANGUAGES ====================

    /**
     * GET /api/languages - Liste toutes les langues
     */
    @GetMapping("/languages")
    public List<LanguageResponse> getAllLanguages() {
        return referenceDataService.getAllLanguages();
    }

    /**
     * GET /api/languages/{id} - Details d'une langue
     */
    @GetMapping("/languages/{id}")
    public LanguageResponse getLanguageById(@PathVariable("id") UUID id) {
        return referenceDataService.getLanguageById(id);
    }

    /**
     * GET /api/languages/code/{code} - Langue par code (fr, en, ar)
     */
    @GetMapping("/languages/code/{code}")
    public LanguageResponse getLanguageByCode(@PathVariable("code") String code) {
        return referenceDataService.getLanguageByCode(code);
    }

    // ==================== SKILLS ====================

    /**
     * GET /api/skills - Liste toutes les competences
     */
    @GetMapping("/skills")
    public List<SkillResponse> getAllSkills() {
        return referenceDataService.getAllSkills();
    }

    /**
     * GET /api/skills/{id} - Details d'une competence
     */
    @GetMapping("/skills/{id}")
    public SkillResponse getSkillById(@PathVariable("id") UUID id) {
        return referenceDataService.getSkillById(id);
    }
}