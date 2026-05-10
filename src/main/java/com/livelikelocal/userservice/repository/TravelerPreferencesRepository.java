package com.livelikelocal.userservice.repository;

import com.livelikelocal.userservice.domain.TravelerPreferences;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface TravelerPreferencesRepository extends JpaRepository<TravelerPreferences, UUID> {
    Optional<TravelerPreferences> findByUserUserId(UUID userId);
}
