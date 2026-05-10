package com.livelikelocal.userservice.service;

import com.livelikelocal.userservice.domain.*;
import com.livelikelocal.userservice.dto.UserMeResponse;
import com.livelikelocal.userservice.dto.user.TravelerPreferencesDto;
import com.livelikelocal.userservice.dto.user.UpdateUserRequest;
import com.livelikelocal.userservice.exception.NotFoundException;
import com.livelikelocal.userservice.mapper.UserMapper;
import com.livelikelocal.userservice.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final TravelerPreferencesRepository travelerPreferencesRepository;
    private final UserTravelStyleRepository userTravelStyleRepository;
    private final UserInterestRepository userInterestRepository;
    private final UserDietaryRestrictionRepository userDietaryRestrictionRepository;

    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    public User save(User user) {
        return userRepository.save(user);
    }

    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    public Optional<User> findById(UUID id) {
        return userRepository.findById(id);
    }

    @Transactional
    public User updateUser(UUID userId, UpdateUserRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("Utilisateur introuvable"));

        userMapper.updateUserFromRequest(request, user);
        return userRepository.save(user);
    }

    @Transactional
    public User updateAvatar(UUID userId, String avatarUrl) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("Utilisateur introuvable"));

        user.setAvatarUrl(avatarUrl);
        return userRepository.save(user);
    }

    @Transactional
    public void deleteUser(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("Utilisateur introuvable"));

        userRepository.delete(user);
    }

    @Transactional(readOnly = true)
    public UserMeResponse getUserProfileWithPreferences(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("Utilisateur introuvable"));

        UserMeResponse response = userMapper.toUserMeResponse(user);
        response.setTravelPreferences(getTravelerPreferences(userId));
        return response;
    }

    @Transactional(readOnly = true)
    public TravelerPreferencesDto getTravelerPreferences(UUID userId) {
        TravelerPreferencesDto.TravelerPreferencesDtoBuilder builder = TravelerPreferencesDto.builder();

        travelerPreferencesRepository.findByUserUserId(userId).ifPresent(prefs -> {
            // Map from new entity fields to DTO (temporary mapping)
            String budgetRange = "MEDIUM"; // Default value
            if (prefs.getBudgetRangeMin() != null && prefs.getBudgetRangeMax() != null) {
                if (prefs.getBudgetRangeMax() <= 100) budgetRange = "LOW";
                else if (prefs.getBudgetRangeMax() <= 300) budgetRange = "MEDIUM";
                else budgetRange = "HIGH";
            }

            builder.budgetRange(budgetRange)
                    .preferHosting(false) // Default value since field doesn't exist in new schema
                    .bio(prefs.getAccessibilityNeeds()); // Use accessibility_needs as bio temporarily
        });

        builder.travelStyles(getTravelStyles(userId));
        builder.interests(getInterests(userId));
        builder.dietaryRestrictions(getDietaryRestrictions(userId));

        return builder.build();
    }

    @Transactional
    public TravelerPreferencesDto updateTravelerPreferences(UUID userId, TravelerPreferencesDto dto) {
        // Upsert traveler_preferences
        TravelerPreferences prefs = travelerPreferencesRepository.findByUserUserId(userId)
                .orElseThrow(() -> new NotFoundException("Utilisateur introuvable"));

        // Map from DTO to new entity fields (temporary mapping)
        if (dto.getBudgetRange() != null) {
            switch (dto.getBudgetRange()) {
                case "LOW" -> {
                    prefs.setBudgetRangeMin(20.0);
                    prefs.setBudgetRangeMax(100.0);
                }
                case "MEDIUM" -> {
                    prefs.setBudgetRangeMin(50.0);
                    prefs.setBudgetRangeMax(200.0);
                }
                case "HIGH" -> {
                    prefs.setBudgetRangeMin(150.0);
                    prefs.setBudgetRangeMax(500.0);
                }
            }
        }

        // Map bio to accessibility_needs temporarily
        prefs.setAccessibilityNeeds(dto.getBio());
        travelerPreferencesRepository.save(prefs);

        // Update travel styles
        userTravelStyleRepository.deleteByUserId(userId);
        if (dto.getTravelStyles() != null) {
            for (String style : dto.getTravelStyles()) {
                userTravelStyleRepository.save(
                        UserTravelStyle.builder().userId(userId).style(style).build()
                );
            }
        }

        // Update interests
        userInterestRepository.deleteByUserId(userId);
        if (dto.getInterests() != null) {
            for (String interest : dto.getInterests()) {
                userInterestRepository.save(
                        UserInterest.builder().userId(userId).interest(interest).build()
                );
            }
        }

        // Update dietary restrictions
        userDietaryRestrictionRepository.deleteByUserId(userId);
        if (dto.getDietaryRestrictions() != null) {
            for (String restriction : dto.getDietaryRestrictions()) {
                userDietaryRestrictionRepository.save(
                        UserDietaryRestriction.builder().userId(userId).restriction(restriction).build()
                );
            }
        }

        return getTravelerPreferences(userId);
    }

    private List<String> getTravelStyles(UUID userId) {
        return userTravelStyleRepository.findByUserId(userId).stream()
                .map(UserTravelStyle::getStyle)
                .toList();
    }

    private List<String> getInterests(UUID userId) {
        return userInterestRepository.findByUserId(userId).stream()
                .map(UserInterest::getInterest)
                .toList();
    }

    private List<String> getDietaryRestrictions(UUID userId) {
        return userDietaryRestrictionRepository.findByUserId(userId).stream()
                .map(UserDietaryRestriction::getRestriction)
                .toList();
    }
}
