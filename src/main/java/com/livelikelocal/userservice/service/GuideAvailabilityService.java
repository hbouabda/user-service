package com.livelikelocal.userservice.service;

import com.livelikelocal.userservice.domain.GuideAvailability;
import com.livelikelocal.userservice.dto.availability.AvailabilityResponse;
import com.livelikelocal.userservice.dto.availability.CreateAvailabilityRequest;
import com.livelikelocal.userservice.dto.availability.UpdateAvailabilityRequest;
import com.livelikelocal.userservice.exception.BadRequestException;
import com.livelikelocal.userservice.exception.NotFoundException;
import com.livelikelocal.userservice.mapper.AvailabilityMapper;
import com.livelikelocal.userservice.repository.GuideAvailabilityRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class GuideAvailabilityService {

    private final GuideAvailabilityRepository availabilityRepository;
    private final AvailabilityMapper availabilityMapper;

    /**
     * Recuperer toutes les disponibilites d'un guide (futures uniquement)
     */
    @Transactional(readOnly = true)
    public List<AvailabilityResponse> getGuideAvailabilities(UUID guideId) {
        List<GuideAvailability> availabilities = availabilityRepository
                .findFutureAvailabilities(guideId, LocalDateTime.now());
        return availabilityMapper.toResponseList(availabilities);
    }

    /**
     * Recuperer toutes les disponibilites d'un guide (toutes)
     */
    @Transactional(readOnly = true)
    public List<AvailabilityResponse> getAllGuideAvailabilities(UUID guideId) {
        List<GuideAvailability> availabilities = availabilityRepository
                .findByGuideIdOrderByStartDateAsc(guideId);
        return availabilityMapper.toResponseList(availabilities);
    }

    /**
     * Creer une nouvelle disponibilite
     */
    @Transactional
    public AvailabilityResponse createAvailability(UUID guideId, CreateAvailabilityRequest request) {
        // Validation: date de fin apres date de debut
        if (request.getEndDate().isBefore(request.getStartDate())) {
            throw new BadRequestException("La date de fin doit etre apres la date de debut");
        }

        // Validation: pas de chevauchement avec les disponibilites existantes
        List<GuideAvailability> overlapping = availabilityRepository.findAvailabilitiesInRange(
                guideId, request.getStartDate(), request.getEndDate());

        if (!overlapping.isEmpty()) {
            throw new BadRequestException("Cette periode chevauche une disponibilite existante");
        }

        GuideAvailability availability = availabilityMapper.toEntity(request, guideId);
        availability = availabilityRepository.save(availability);

        return availabilityMapper.toResponse(availability);
    }

    /**
     * Mettre a jour une disponibilite
     */
    @Transactional
    public AvailabilityResponse updateAvailability(UUID guideId, UUID availabilityId, UpdateAvailabilityRequest request) {
        GuideAvailability availability = availabilityRepository.findById(availabilityId)
                .orElseThrow(() -> new NotFoundException("Disponibilite introuvable"));

        // Verifier que la disponibilite appartient au guide
        if (!availability.getGuideId().equals(guideId)) {
            throw new BadRequestException("Cette disponibilite ne vous appartient pas");
        }

        // Mise a jour des champs
        if (request.getStartDate() != null) {
            availability.setStartDate(request.getStartDate());
        }
        if (request.getEndDate() != null) {
            availability.setEndDate(request.getEndDate());
        }
        if (request.getIsAvailable() != null) {
            availability.setIsAvailable(request.getIsAvailable());
        }

        // Validation: date de fin apres date de debut
        if (availability.getEndDate().isBefore(availability.getStartDate())) {
            throw new BadRequestException("La date de fin doit etre apres la date de debut");
        }

        availability = availabilityRepository.save(availability);
        return availabilityMapper.toResponse(availability);
    }

    /**
     * Supprimer une disponibilite
     */
    @Transactional
    public void deleteAvailability(UUID guideId, UUID availabilityId) {
        GuideAvailability availability = availabilityRepository.findById(availabilityId)
                .orElseThrow(() -> new NotFoundException("Disponibilite introuvable"));

        // Verifier que la disponibilite appartient au guide
        if (!availability.getGuideId().equals(guideId)) {
            throw new BadRequestException("Cette disponibilite ne vous appartient pas");
        }

        availabilityRepository.delete(availability);
    }

    /**
     * Verifier si un guide est disponible pour une periode
     */
    @Transactional(readOnly = true)
    public boolean isGuideAvailable(UUID guideId, LocalDateTime startDate, LocalDateTime endDate) {
        return availabilityRepository.isGuideAvailable(guideId, startDate, endDate);
    }

    /**
     * Recuperer les disponibilites d'un guide pour une periode
     */
    @Transactional(readOnly = true)
    public List<AvailabilityResponse> getAvailabilitiesInRange(UUID guideId, LocalDateTime startDate, LocalDateTime endDate) {
        List<GuideAvailability> availabilities = availabilityRepository
                .findAvailabilitiesInRange(guideId, startDate, endDate);
        return availabilityMapper.toResponseList(availabilities);
    }
}