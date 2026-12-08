package com.codefort.codefort_backend.dtos.response;

import com.codefort.codefort_backend.enums.UserStatus;

import java.time.Instant;
import java.util.UUID;

public record UserResponse(
    UUID id,
    String email,
    UserStatus status,
    Instant createdAt
) {}

