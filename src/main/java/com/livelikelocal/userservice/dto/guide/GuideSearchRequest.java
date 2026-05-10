package com.livelikelocal.userservice.dto.guide;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GuideSearchRequest {

    private UUID cityId;
    private String cityName;
    private String guideType; // AMATEUR, PRO
    private Double minRating;
    private Double maxHourlyRate;
    private List<String> skills;
    private List<String> languages;
}
