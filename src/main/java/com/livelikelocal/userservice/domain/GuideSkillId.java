package com.livelikelocal.userservice.domain;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class GuideSkillId implements Serializable {

    private UUID guideProfileId;
    private UUID skillId;
}
