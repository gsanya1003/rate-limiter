package com.example.rate_limiter.service;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;
import java.util.UUID;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.slf4j.ILoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import  org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class RedisAuthService {

    private final StringRedisTemplate redis;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
    private final SecretKeySpec hmacKey;
    private final long tokenTtlSeconds;

    private static final Logger log = LoggerFactory.getLogger(RedisAuthService.class);

    public RedisAuthService(
            StringRedisTemplate redis,
            @Value("${app.token.secret}") String secret,
            @Value("${app.token.ttl-seconds:86400}") long tokenTtlSeconds) {
        this.redis = redis;
        this.hmacKey = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        this.tokenTtlSeconds = tokenTtlSeconds;
    }

    public String register(String username, String rawPassword) {
        String normalizedUser = username.trim().toLowerCase();
        String userId = UUID.randomUUID().toString();
        String lockKey = "username:index:" + normalizedUser;

        Boolean claimed = redis.opsForValue().setIfAbsent(lockKey, userId);
        if (Boolean.FALSE.equals(claimed)) {
            throw new IllegalArgumentException("Username already exists");
        }

        String userKey = "user:" + normalizedUser;
        redis.opsForHash().putAll(userKey, Map.of(
                "userId", userId,
                "username", normalizedUser,
                "passwordHash", encoder.encode(rawPassword)
        ));
        return userId;
    }

    public String login(String username, String rawPassword) {
        String normalizedUser = username.trim().toLowerCase();
        Map<Object, Object> user = redis.opsForHash().entries("user:" + normalizedUser);
        if (user.isEmpty()) {
            throw new IllegalArgumentException("Invalid credentials");
        }

        String userId = (String) user.get("userId");
        String hash = (String) user.get("passwordHash");
        if (!encoder.matches(rawPassword, hash)) {
            throw new IllegalArgumentException("Invalid credentials");
        }

        long expEpochSec = Instant.now().plusSeconds(tokenTtlSeconds).getEpochSecond();
        String payload = Base64.getUrlEncoder().withoutPadding()
                .encodeToString((userId + ":" + expEpochSec).getBytes(StandardCharsets.UTF_8));
        String sig = sign(payload);
        log.info(payload +"."+sig);
        return payload + "." + sig;
    }

    public String verifyAndExtractUserId(String token) {
        String[] parts = token.split("\\.");
        if (parts.length != 2) {
            throw new SecurityException("Malformed token");
        }
        String expectedSig = sign(parts[0]);
        if (!MessageDigest.isEqual(
                expectedSig.getBytes(StandardCharsets.UTF_8),
                parts[1].getBytes(StandardCharsets.UTF_8))) {
            throw new SecurityException("Invalid token signature");
        }

        String decoded = new String(Base64.getUrlDecoder().decode(parts[0]), StandardCharsets.UTF_8);
        String[] fields = decoded.split(":");
        long expEpochSec = Long.parseLong(fields[1]);
        if (Instant.now().getEpochSecond() > expEpochSec) {
            throw new SecurityException("Token expired");
        }
        return fields[0];
    }

    private String sign(String data) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(hmacKey);
            byte[] raw = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(raw);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Failed to sign token", e);
        }
    }
}