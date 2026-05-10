package com.livelikelocal.userservice.repository;

import com.livelikelocal.userservice.domain.GuideAvailability;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface GuideAvailabilityRepository extends JpaRepository<GuideAvailability, UUID> {

    /**
     * Trouver toutes les disponibilites d'un guide
     */
    List<GuideAvailability> findByGuideIdOrderByStartDateAsc(UUID guideId);

    /**
     * Trouver les disponibilites futures d'un guide
     */
    @Query("SELECT ga FROM GuideAvailability ga " +
            "WHERE ga.guideId = :guideId " +
            "AND ga.endDate >= :now " +
            "ORDER BY ga.startDate ASC")
    List<GuideAvailability> findFutureAvailabilities(
            @Param("guideId") UUID guideId,
            @Param("now") LocalDateTime now
    );

    /**
     * Trouver les disponibilites d'un guide pour une periode donnee
     */
    @Query("SELECT ga FROM GuideAvailability ga " +
            "WHERE ga.guideId = :guideId " +
            "AND ga.isAvailable = true " +
            "AND ga.startDate <= :endDate " +
            "AND ga.endDate >= :startDate")
    List<GuideAvailability> findAvailabilitiesInRange(
            @Param("guideId") UUID guideId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );

    /**
     * Verifier si un guide est disponible pour une periode
     */
    @Query("SELECT CASE WHEN COUNT(ga) > 0 THEN true ELSE false END " +
            "FROM GuideAvailability ga " +
            "WHERE ga.guideId = :guideId " +
            "AND ga.isAvailable = true " +
            "AND ga.startDate <= :startDate " +
            "AND ga.endDate >= :endDate")
    boolean isGuideAvailable(
            @Param("guideId") UUID guideId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );

    /**
     * Supprimer les disponibilites passees
     */
    @Query("DELETE FROM GuideAvailability ga WHERE ga.guideId = :guideId AND ga.endDate < :now")
    void deletePastAvailabilities(@Param("guideId") UUID guideId, @Param("now") LocalDateTime now);
}
