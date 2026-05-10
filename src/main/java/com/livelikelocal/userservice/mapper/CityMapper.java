package com.livelikelocal.userservice.mapper;

import com.livelikelocal.userservice.domain.City;
import com.livelikelocal.userservice.dto.CityResponse;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface CityMapper {

    CityResponse toResponse(City city);
}