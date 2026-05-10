package com.livelikelocal.userservice.repository;

import com.livelikelocal.userservice.domain.UserTravelStyle;
import com.livelikelocal.userservice.domain.UserTravelStyleId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface UserTravelStyleRepository extends JpaRepository<UserTravelStyle, UserTravelStyleId> {
    List<UserTravelStyle> findByUserId(UUID userId);

    @Modifying
    @Query("DELETE FROM UserTravelStyle u WHERE u.userId = :userId")
    void deleteByUserId(UUID userId);
}
