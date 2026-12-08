package com.codefort.codefort_backend.controllers;

import com.codefort.codefort_backend.dtos.request.CreateUserRequest;
import com.codefort.codefort_backend.dtos.response.UserResponse;
import com.codefort.codefort_backend.entities.User;
import com.codefort.codefort_backend.mappers.UserMapper;
import com.codefort.codefort_backend.services.UserService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {

    private final UserService userService;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public UserController(
            UserService userService,
            UserMapper userMapper,
            PasswordEncoder passwordEncoder
    ) {
        this.userService = userService;
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping
    public ResponseEntity<UserResponse> createUser(
            @Valid @RequestBody CreateUserRequest request
    ) {
        String passwordHash = passwordEncoder.encode(request.password());

        User user = userService.createUser(
                request.email(),
                passwordHash
        );

        UserResponse response = userMapper.toResponse(user);

        URI location = URI.create("/api/v1/users/" + user.getId());

        return ResponseEntity
                .created(location)
                .body(response);
    }
}
