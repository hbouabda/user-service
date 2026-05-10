package com.livelikelocal.userservice.repository;

import com.livelikelocal.userservice.domain.PhotoAlbum;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface PhotoAlbumRepository extends JpaRepository<PhotoAlbum, UUID> {

    List<PhotoAlbum> findByGuideProfileGuideProfileIdAndIsPublicTrueOrderByOrderIndexAsc(UUID guideProfileId);

    List<PhotoAlbum> findByGuideProfileGuideProfileIdOrderByOrderIndexAsc(UUID guideProfileId);

    // Méthode paginée pour récupérer les albums publics d'un guide
    Page<PhotoAlbum> findByGuideProfileGuideProfileIdAndIsPublicOrderByOrderIndexAsc(UUID guideProfileId, boolean isPublic, Pageable pageable);
}