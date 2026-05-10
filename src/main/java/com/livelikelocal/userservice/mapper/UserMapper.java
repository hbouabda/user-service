package com.livelikelocal.userservice.mapper;

import com.livelikelocal.userservice.domain.User;
import com.livelikelocal.userservice.dto.UserMeResponse;
import com.livelikelocal.userservice.dto.UserResponse;
import com.livelikelocal.userservice.dto.auth.RegisterRequest;
import com.livelikelocal.userservice.dto.user.UpdateUserRequest;
import com.livelikelocal.userservice.dto.user.UserPublicResponse;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring")
public interface UserMapper {

    @Mapping(target = "userId", ignore = true)
    @Mapping(target = "email", expression = "java(request.getEmail().toLowerCase())")
    @Mapping(target = "passwordHash", source = "encodedPassword")
    @Mapping(target = "avatarUrl", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    User toEntity(RegisterRequest request, String encodedPassword);

    @Mapping(target = "id", source = "userId")
    UserMeResponse toUserMeResponse(User user);

    @Mapping(target = "id", source = "userId")
    UserPublicResponse toUserPublicResponse(User user);

    UserResponse toResponse(User user);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "userId", ignore = true)
    @Mapping(target = "email", ignore = true)
    @Mapping(target = "passwordHash", ignore = true)
    @Mapping(target = "role", ignore = true)
    @Mapping(target = "avatarUrl", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    void updateUserFromRequest(UpdateUserRequest request, @MappingTarget User user);
}
