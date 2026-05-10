package com.livelikelocal.userservice.repository;

import com.livelikelocal.userservice.domain.UserDietaryRestriction;
import com.livelikelocal.userservice.domain.UserDietaryRestrictionId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface UserDietaryRestrictionRepository extends JpaRepository<UserDietaryRestriction, UserDietaryRestrictionId> {
    List<UserDietaryRestriction> findByUserId(UUID userId);

    @Modifying
    @Query("DELETE FROM UserDietaryRestriction u WHERE u.userId = :userId")
    void deleteByUserId(UUID userId);
}
