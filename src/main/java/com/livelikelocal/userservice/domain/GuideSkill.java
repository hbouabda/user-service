package com.livelikelocal.userservice.domain;

import jakarta.persistence.*;
import lombok.*;
import java.util.UUID;

@Entity
@Table(name = "guide_skill")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@IdClass(GuideSkillId.class)
public class GuideSkill {

    @Id
    @Column(name = "guide_profile_id", columnDefinition = "uuid")
    private UUID guideProfileId;

    @Id
    @Column(name = "skill_id", columnDefinition = "uuid")
    private UUID skillId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "guide_profile_id", insertable = false, updatable = false)
    private GuideProfile guideProfile;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "skill_id", insertable = false, updatable = false)
    private Skill skill;
}
