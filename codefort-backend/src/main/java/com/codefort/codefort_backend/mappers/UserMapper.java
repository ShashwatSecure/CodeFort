package com.codefort.codefort_backend.mappers;

import com.codefort.codefort_backend.entities.User;

import org.mapstruct.Mapper;

import com.codefort.codefort_backend.dtos.response.UserResponse;

@Mapper(componentModel = "spring")
public interface UserMapper {

    UserResponse toResponse(User user);
}
