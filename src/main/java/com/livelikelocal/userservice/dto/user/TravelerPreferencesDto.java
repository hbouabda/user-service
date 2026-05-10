package com.livelikelocal.userservice.dto.user;

import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TravelerPreferencesDto {

    private List<String> travelStyles;
    private List<String> interests;
    private List<String> dietaryRestrictions;
    private String budgetRange;
    private Boolean preferHosting;
    private String bio;
}
