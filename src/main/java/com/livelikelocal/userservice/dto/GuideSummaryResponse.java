package com.livelikelocal.userservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GuideSummaryResponse {

    UUID userId;
    String firstName;
    String lastName;
    String guideType;
    Double hourlyRate;
    Double dailyRate;
}
