package com.livelikelocal.userservice.repository;

import com.livelikelocal.userservice.domain.UserInterest;
import com.livelikelocal.userservice.domain.UserInterestId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface UserInterestRepository extends JpaRepository<UserInterest, UserInterestId> {
    List<UserInterest> findByUserId(UUID userId);

    @Modifying
    @Query("DELETE FROM UserInterest u WHERE u.userId = :userId")
    void deleteByUserId(UUID userId);
}
