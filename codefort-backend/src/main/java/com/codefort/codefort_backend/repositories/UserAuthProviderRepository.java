package com.codefort.codefort_backend.repositories;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.codefort.codefort_backend.entities.UserAuthProvider;

public interface UserAuthProviderRepository
        extends JpaRepository<UserAuthProvider, UUID> {

    Optional<UserAuthProvider> findByProviderAndProviderUserId(
            String provider,
            String providerUserId
    );

    List<UserAuthProvider> findAllByUser_Id(UUID userId);
}
