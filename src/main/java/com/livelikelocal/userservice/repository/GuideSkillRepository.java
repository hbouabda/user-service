package com.livelikelocal.userservice.repository;

import com.livelikelocal.userservice.domain.GuideSkill;
import com.livelikelocal.userservice.domain.GuideSkillId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface GuideSkillRepository extends JpaRepository<GuideSkill, GuideSkillId> {

    List<GuideSkill> findByGuideProfileId(UUID guideProfileId);

    void deleteByGuideProfileId(UUID guideProfileId);
}
