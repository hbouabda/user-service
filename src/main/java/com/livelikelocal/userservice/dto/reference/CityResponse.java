package com.livelikelocal.userservice.dto.reference;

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

    private UUID id;
    private String name;
    private String country;
    private String imageUrl;
}
