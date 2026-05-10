package com.livelikelocal.userservice.repository;

import com.livelikelocal.userservice.domain.LocalExperience;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface LocalExperienceRepository extends JpaRepository<LocalExperience, UUID> {

    List<LocalExperience> findByGuideProfileGuideProfileIdAndIsActiveTrue(UUID guideProfileId);

    List<LocalExperience> findByGuideProfileGuideProfileId(UUID guideProfileId);

    /**
     * Récupère les expériences les plus récentes d'un guide, triées par date de création décroissante
     * @param guideProfileId ID du profil guide
     * @param pageRequest Pagination (ex: PageRequest.of(0, 50))
     * @return Liste des expériences récentes
     */
    @Query("SELECT e FROM LocalExperience e WHERE e.guideProfile.guideProfileId = :guideProfileId AND e.isActive = true ORDER BY e.createdAt DESC")
    List<LocalExperience> findRecentExperiences(@Param("guideProfileId") UUID guideProfileId, PageRequest pageRequest);

    /**
     * Récupère les expériences les plus récentes de tous les guides actifs, triées par date de création décroissante
     * @param pageRequest Pagination (ex: PageRequest.of(0, 20))
     * @return Liste des expériences récentes de tous les guides
     */
    @Query("SELECT DISTINCT e FROM LocalExperience e " +
           "JOIN FETCH e.guideProfile gp " +
           "JOIN FETCH gp.user u " +
           "JOIN FETCH gp.city c " +
           "LEFT JOIN FETCH e.albums a " +
           "WHERE e.isActive = true " +
           "ORDER BY e.createdAt DESC")
    List<LocalExperience> findAllRecentExperiences(PageRequest pageRequest);

    /**
     * Récupère les expériences d'un guide avec pagination
     * @param guideProfileId ID du profil guide
     * @param pageable Paramètres de pagination
     * @return Page d'expériences du guide
     */
    @Query("SELECT e FROM LocalExperience e " +
           "LEFT JOIN FETCH e.albums a " +
           "WHERE e.guideProfile.guideProfileId = :guideProfileId AND e.isActive = true " +
           "ORDER BY e.createdAt DESC")
    Page<LocalExperience> findByGuideProfileGuideProfileIdOrderByCreatedAtDesc(@Param("guideProfileId") UUID guideProfileId, Pageable pageable);
}