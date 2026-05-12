package com.myapps.hub.user.mapper;

import com.myapps.hub.shared.mapper.EntityMapper;
import com.myapps.hub.user.dto.UserRequest;
import com.myapps.hub.user.dto.UserResponse;
import com.myapps.hub.user.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface UserMapper extends EntityMapper<User, UserResponse> {

    User toEntity(UserRequest request);

    UserResponse toDto(User user);

    void updateEntity(UserRequest request, @MappingTarget User user);
}
