package com.codefort.codefort_backend.services;

import java.util.Locale;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.codefort.codefort_backend.entities.User;
import com.codefort.codefort_backend.repositories.UserRepository;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional
    public User createUser(String email, String passwordHash) {

        String normalizedEmail = normalizeEmail(email);

        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new IllegalArgumentException(
                    "An account with this email already exists."
            );
        }
        
        User user = User.builder()
            .email(normalizedEmail)
            .passwordHash(passwordHash)
            .build();

        return userRepository.save(user);

    }

    @Transactional(readOnly = true)
    public User getUserById(UUID userId) {

        return userRepository.findById(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found.")
                );
    }

    @Transactional(readOnly = true)
    public User getUserByEmail(String email) {

        String normalizedEmail = normalizeEmail(email);

        return userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found.")
                );
    }

    @Transactional(readOnly = true)
    public boolean userExists(String email) {

        return userRepository.existsByEmail(normalizeEmail(email));
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
