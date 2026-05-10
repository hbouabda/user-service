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
public class CityResponse {

    private UUID cityId;
    private String cityName;
    private String country;
    private Double latitude;
    private Double longitude;
    private String imageUrl;
}