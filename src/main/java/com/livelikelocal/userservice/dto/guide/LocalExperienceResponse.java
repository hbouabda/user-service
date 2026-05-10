package com.livelikelocal.userservice.dto.guide;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LocalExperienceResponse {

    private UUID experienceId;
    private String title;
    private String description;
    private String duration;
    private Double price;
    private Integer maxParticipants;
    private String includes;
    private String meetingPoint;
    private boolean isActive;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}