package com.rasberryspotify.core.map;

import com.rasberryspotify.core.dto.user.UserResponse;
import com.rasberryspotify.core.dto.user.UserUpdateRequest;
import com.rasberryspotify.core.entities.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface UserMapper {
    UserResponse toResponse(User user);

    @Mapping(target = "avatarUrl", ignore = true)
    @Mapping(target = "avatarKey", ignore = true)
    void updateFromRequest(@MappingTarget User user, UserUpdateRequest request);
}
