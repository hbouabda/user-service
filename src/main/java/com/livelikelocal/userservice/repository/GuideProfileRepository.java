package com.livelikelocal.userservice.repository;

import com.livelikelocal.userservice.domain.GuideProfile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface GuideProfileRepository extends JpaRepository<GuideProfile, UUID>, JpaSpecificationExecutor<GuideProfile> {

    Optional<GuideProfile> findByUser_UserId(UUID userId);

    @Query("SELECT gp FROM GuideProfile gp " +
            "JOIN FETCH gp.user u " +
            "JOIN FETCH gp.city c " +
            "WHERE gp.guideProfileId = :id")
    Optional<GuideProfile> findByIdWithDetails(@Param("id") UUID id);

    @Query("SELECT gp FROM GuideProfile gp " +
            "JOIN FETCH gp.user u " +
            "JOIN FETCH gp.city c " +
            "WHERE u.userId = :userId")
    Optional<GuideProfile> findByUserIdWithDetails(@Param("userId") UUID userId);

    List<GuideProfile> findByCity_CityId(UUID cityId);

    List<GuideProfile> findByGuideType(String guideType);

    @Query("SELECT DISTINCT gp FROM GuideProfile gp " +
            "JOIN FETCH gp.user u " +
            "LEFT JOIN FETCH gp.city c " +
            "WHERE (CAST(:cityId AS uuid) IS NULL OR c.cityId = :cityId) " +
            "AND (CAST(:guideType AS string) IS NULL OR gp.guideType = :guideType) " +
            "AND (CAST(:minRating AS double) IS NULL OR gp.averageRating >= :minRating) " +
            "AND (CAST(:maxHourlyRate AS double) IS NULL OR gp.hourlyRate <= :maxHourlyRate)")
    List<GuideProfile> searchGuides(
            @Param("cityId") UUID cityId,
            @Param("guideType") String guideType,
            @Param("minRating") Double minRating,
            @Param("maxHourlyRate") Double maxHourlyRate
    );

    // ===================== OPTIMIZED QUERIES (uses v1.7 indexes) =====================

    /**
     * Fast search using composite index: idx_guide_search (city_id, is_verified, average_rating DESC)
     * This is THE critical query for guide search performance
     */
    @Query("SELECT gp FROM GuideProfile gp " +
            "JOIN FETCH gp.user u " +
            "JOIN FETCH gp.city c " +
            "WHERE gp.city.cityId = :cityId " +
            "AND gp.isVerified = true " +
            "AND gp.averageRating >= :minRating " +
            "ORDER BY gp.averageRating DESC")
    Page<GuideProfile> findVerifiedGuidesByCityAndRating(
            @Param("cityId") UUID cityId,
            @Param("minRating") Double minRating,
            Pageable pageable
    );

    /**
     * Find all verified guides (uses idx_guide_verified_rating)
     */
    @Query("SELECT gp FROM GuideProfile gp " +
            "WHERE gp.isVerified = true " +
            "ORDER BY gp.averageRating DESC")
    Page<GuideProfile> findAllVerifiedGuides(Pageable pageable);

    /**
     * Find guides by type (uses idx_guide_type)
     */
    Page<GuideProfile> findByGuideTypeOrderByAverageRatingDesc(String guideType, Pageable pageable);

    /**
     * Find guides offering hosting (uses idx_guide_offers_hosting)
     */
    @Query("SELECT gp FROM GuideProfile gp " +
            "JOIN FETCH gp.user u " +
            "JOIN FETCH gp.city c " +
            "WHERE gp.offersHosting = true " +
            "AND (:cityId IS NULL OR gp.city.cityId = :cityId) " +
            "ORDER BY gp.averageRating DESC")
    Page<GuideProfile> findGuidesWithHosting(@Param("cityId") UUID cityId, Pageable pageable);

    /**
     * Find top-rated guides in a city (optimized with composite index)
     */
    @Query("SELECT gp FROM GuideProfile gp " +
            "WHERE gp.city.cityId = :cityId " +
            "AND gp.averageRating >= 4.0 " +
            "AND gp.reviewCount >= 5 " +
            "ORDER BY gp.averageRating DESC, gp.reviewCount DESC")
    List<GuideProfile> findTopRatedGuidesInCity(@Param("cityId") UUID cityId, Pageable pageable);

    /**
     * Recent guides (uses idx_guide_created_at)
     */
    @Query("SELECT gp FROM GuideProfile gp " +
            "JOIN FETCH gp.user u " +
            "ORDER BY gp.createdAt DESC")
    Page<GuideProfile> findRecentGuides(Pageable pageable);

    /**
     * Count guides by status (optimized with indexes)
     */
    @Query("SELECT COUNT(gp) FROM GuideProfile gp WHERE gp.isVerified = true")
    Long countVerifiedGuides();

    @Query("SELECT COUNT(gp) FROM GuideProfile gp WHERE gp.guideType = :guideType")
    Long countGuidesByType(@Param("guideType") String guideType);

    @Query("SELECT COUNT(gp) FROM GuideProfile gp WHERE gp.city.cityId = :cityId")
    Long countGuidesInCity(@Param("cityId") UUID cityId);

    /**
     * Advanced search with all filters (leverages multiple indexes)
     */
    @Query("SELECT gp FROM GuideProfile gp " +
            "JOIN FETCH gp.user u " +
            "JOIN FETCH gp.city c " +
            "WHERE (:cityId IS NULL OR gp.city.cityId = :cityId) " +
            "AND (:guideType IS NULL OR gp.guideType = :guideType) " +
            "AND (:isVerified IS NULL OR gp.isVerified = :isVerified) " +
            "AND (:minRating IS NULL OR gp.averageRating >= :minRating) " +
            "AND (:maxHourlyRate IS NULL OR gp.hourlyRate <= :maxHourlyRate) " +
            "AND (:offersHosting IS NULL OR gp.offersHosting = :offersHosting) " +
            "ORDER BY gp.averageRating DESC, gp.reviewCount DESC")
    Page<GuideProfile> searchGuidesAdvanced(
            @Param("cityId") UUID cityId,
            @Param("guideType") String guideType,
            @Param("isVerified") Boolean isVerified,
            @Param("minRating") Double minRating,
            @Param("maxHourlyRate") Double maxHourlyRate,
            @Param("offersHosting") Boolean offersHosting,
            Pageable pageable
    );
}
