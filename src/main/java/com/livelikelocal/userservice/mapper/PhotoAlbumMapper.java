package com.livelikelocal.userservice.mapper;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.livelikelocal.userservice.domain.PhotoAlbum;
import com.livelikelocal.userservice.dto.guide.PhotoAlbumResponse;
import lombok.extern.slf4j.Slf4j;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;

import java.util.ArrayList;
import java.util.List;

@Mapper(componentModel = "spring")
public abstract class PhotoAlbumMapper {

    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(PhotoAlbumMapper.class);

    public abstract PhotoAlbumResponse toResponse(PhotoAlbum photoAlbum);

    public abstract List<PhotoAlbumResponse> toResponseList(List<PhotoAlbum> photoAlbums);
}