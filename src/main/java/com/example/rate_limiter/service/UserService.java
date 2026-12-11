/*package com.example.rate_limiter.service;

import com.example.rate_limiter.entity.User;
import com.example.rate_limiter.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final Clock clock;

    public UserService(UserRepository userRepository, Clock clock) {
        this.userRepository = userRepository;
        this.clock = clock;
    }

    public User createUser(String firstName, String lastName) {
        UUID id = UUID.randomUUID();
        User user = new User(id, firstName, lastName, Instant.now(clock));
        return userRepository.save(user);
    }

    public Optional<User> findById(String rawId) {
        Optional<UUID> parsedId = parseUuid(rawId);
        if (parsedId.isEmpty()) {
            return Optional.empty();
        }
        return userRepository.findById(parsedId.get());
    }

    public Optional<User> findOrCreateById(String rawId, String first, String last) {
        Optional<UUID> parsedId = parseUuid(rawId);
        if (parsedId.isEmpty()) {
            return Optional.empty();
        }

        UUID uuid = parsedId.get();
        return Optional.of(
                userRepository.findById(uuid)
                        .orElseGet(() -> userRepository.save(
                                new User(uuid, first, last, Instant.now(clock))
                        ))
        );
    }

    private Optional<UUID> parseUuid(String rawId) {
        if (rawId == null || rawId.isBlank()) {
            return Optional.empty();
        }
        try {
            return Optional.of(UUID.fromString(rawId.trim()));
        } catch (IllegalArgumentException ex) {
            return Optional.empty();
        }
    }
}*/