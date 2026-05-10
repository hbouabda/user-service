package com.livelikelocal.userservice.mapper;

import com.livelikelocal.userservice.domain.LocalExperience;
import com.livelikelocal.userservice.dto.guide.LocalExperienceResponse;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface LocalExperienceMapper {

    LocalExperienceResponse toResponse(LocalExperience localExperience);

    List<LocalExperienceResponse> toResponseList(List<LocalExperience> localExperiences);
}