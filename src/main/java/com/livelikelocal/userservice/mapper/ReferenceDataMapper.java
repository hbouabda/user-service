package com.livelikelocal.userservice.mapper;

import com.livelikelocal.userservice.domain.City;
import com.livelikelocal.userservice.domain.Language;
import com.livelikelocal.userservice.domain.Skill;
import com.livelikelocal.userservice.dto.reference.CityResponse;
import com.livelikelocal.userservice.dto.reference.LanguageResponse;
import com.livelikelocal.userservice.dto.reference.SkillResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ReferenceDataMapper {

    @Mapping(target = "id", source = "cityId")
    @Mapping(target = "name", source = "cityName")
    CityResponse toCityResponse(City city);

    List<CityResponse> toCityResponseList(List<City> cities);

    @Mapping(target = "id", source = "languageId")
    LanguageResponse toLanguageResponse(Language language);

    List<LanguageResponse> toLanguageResponseList(List<Language> languages);

    @Mapping(target = "id", source = "skillId")
    SkillResponse toSkillResponse(Skill skill);

    List<SkillResponse> toSkillResponseList(List<Skill> skills);
}