package com.livelikelocal.userservice.mapper;

import com.livelikelocal.userservice.domain.GuideAvailability;
import com.livelikelocal.userservice.dto.availability.AvailabilityResponse;
import com.livelikelocal.userservice.dto.availability.CreateAvailabilityRequest;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;
import java.util.UUID;

@Mapper(componentModel = "spring")
public interface AvailabilityMapper {

    @Mapping(target = "id", source = "availabilityId")
    AvailabilityResponse toResponse(GuideAvailability availability);

    List<AvailabilityResponse> toResponseList(List<GuideAvailability> availabilities);

    @Mapping(target = "availabilityId", ignore = true)
    @Mapping(target = "guideId", source = "guideId")
    @Mapping(target = "guide", ignore = true)
    GuideAvailability toEntity(CreateAvailabilityRequest request, UUID guideId);
}