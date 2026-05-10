package com.livelikelocal.userservice.repository;

import com.livelikelocal.userservice.domain.UserLanguage;
import com.livelikelocal.userservice.domain.UserLanguageId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface UserLanguageRepository extends JpaRepository<UserLanguage, UserLanguageId> {

    List<UserLanguage> findByUserId(UUID userId);

    void deleteByUserId(UUID userId);
}
