/*package com.example.rate_limiter.service;

import com.example.rate_limiter.TokenBucket;
import com.example.rate_limiter.entity.RateLimiter;
import com.example.rate_limiter.repository.RateLimiterRepo;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class RateLimiterService {
      //private final Map<String, TokenBucket> buckets = new ConcurrentHashMap<>();
      private final RateLimiterRepo rateLimiterRepo;
      private final UserService userService;
      private final long capacity;
      private final long refillPerSecond;
      private final Clock clock;

      public RateLimiterService(
              RateLimiterRepo rateLimiterRepo, UserService userService,
              @Value("${rate-limiter.capacity:25}") long capacity,
              @Value("${rate-limiter.refill-per-second:5}") long refillPerSecond,
              Clock clock) {
          this.rateLimiterRepo = rateLimiterRepo;
          this.userService = userService;
            this.capacity = capacity;
            this.refillPerSecond = refillPerSecond;
            this.clock = clock;
      }

    @Transactional
    public  boolean allowRequest(String userId, String firstName, String lastName){
          return userService.findOrCreateById(userId, firstName, lastName)
                  .map(user -> consumeToken("user:" + user.getUuid()))
                  .orElse(false);
    }

    private boolean consumeToken(String bucketKey){
        Instant now = Instant.now(clock);
        if (bucketKey == null || bucketKey.isBlank()) {
            throw new IllegalArgumentException("bucketKey must not be null or blank");
        }
        RateLimiter bucket = rateLimiterRepo.findByIdForUpdate(bucketKey)
                .orElseGet(() -> new RateLimiter(bucketKey, capacity, now));

        double currentTokens = bucket.getToken();
        Instant lastRefill = bucket.getRefilmillisec();

        if (now.isAfter(lastRefill)) {
            long elapsedMillis = Duration.between(lastRefill, now).toMillis();
            double tokensToAdd = (elapsedMillis / 1000.0) * refillPerSecond;
            currentTokens = Math.min(capacity, currentTokens + tokensToAdd);
            lastRefill = now;
        }

        if (currentTokens >= 1.0) {
            bucket.setToken(currentTokens - 1.0);
            bucket.setRefilmillisec(lastRefill);
            rateLimiterRepo.save(bucket);
            return true;
        }

        bucket.setToken(currentTokens);
        bucket.setRefilmillisec(lastRefill);
        rateLimiterRepo.save(bucket);
        return false;
    }


      }*/

package com.example.rate_limiter.service;

import com.example.rate_limiter.entity.RateLimiter;
import com.example.rate_limiter.repository.RateLimiterRepo;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;

@Service
public class RateLimiterService {

    private static final Logger log = LoggerFactory.getLogger(RateLimiterService.class);

    private final RateLimiterRepo rateLimiterRepo;
    private final UserService userService;
    private final long capacity;
    private final long refillPerSecond;
    private final Clock clock;

    public RateLimiterService(
            RateLimiterRepo rateLimiterRepo,
            UserService userService,
            @Value("${rate-limiter.capacity:25}") long capacity,
            @Value("${rate-limiter.refill-per-second:5}") long refillPerSecond,
            Clock clock) {
        this.rateLimiterRepo = rateLimiterRepo;
        this.userService = userService;
        this.capacity = capacity;
        this.refillPerSecond = refillPerSecond;
        this.clock = clock;
    }

    @Transactional
    public boolean allowRequest(String userId, String firstName, String lastName) {
        return userService.findOrCreateById(userId, firstName, lastName)
                .map(user -> consumeToken("user:" + user.getUuid()))
                .orElse(false);
    }

    private boolean consumeToken(String bucketKey) {
        Instant now = Instant.now(clock);
        if (bucketKey == null || bucketKey.isBlank()) {
            throw new IllegalArgumentException("bucketKey must not be null or blank");
        }

        RateLimiter bucket = rateLimiterRepo.findByBucketKeyForUpdate(bucketKey)
                .orElseGet(() -> new RateLimiter(bucketKey, capacity, now));

        double beforeTokens = bucket.getToken();
        double currentTokens = beforeTokens;
        Instant lastRefill = bucket.getRefilmillisec() != null ? bucket.getRefilmillisec() : now;

        long elapsedMillis = 0L;
        double tokensToAdd = 0.0;

        if (now.isAfter(lastRefill)) {
            elapsedMillis = Duration.between(lastRefill, now).toMillis();
            tokensToAdd = (elapsedMillis / 1000.0) * refillPerSecond;
            currentTokens = Math.min(capacity, currentTokens + tokensToAdd);
            lastRefill = now;
        }

        boolean allowed = currentTokens >= 1.0;
        double finalTokens = allowed ? currentTokens - 1.0 : currentTokens;

        bucket.setToken(finalTokens);
        bucket.setRefilmillisec(lastRefill);
        rateLimiterRepo.save(bucket);

        log.info(
                "bucket={} allowed={} before={} elapsedMillis={} tokensToAdd={} afterCap={} finalTokens={} lastRefill={}",
                bucketKey, allowed, beforeTokens, elapsedMillis, tokensToAdd, currentTokens, finalTokens, lastRefill
        );

        return allowed;
    }

    @Scheduled(fixedRate = 1000)
    @Transactional
    public void refillTokensInBackground() {
        Instant now = Instant.now(clock);
        List<RateLimiter> buckets = rateLimiterRepo.findAll();

        for (RateLimiter bucket : buckets) {
            double currentTokens = bucket.getToken();
            if (currentTokens >= capacity) {
                bucket.setRefilmillisec(now);
                continue;
            }

            Instant lastRefill = bucket.getRefilmillisec() != null ? bucket.getRefilmillisec() : now;
            long elapsedMillis = Math.max(0L, Duration.between(lastRefill, now).toMillis());
            if (elapsedMillis <= 0L) {
                continue;
            }

            double tokensToAdd = (elapsedMillis / 1000.0) * refillPerSecond;
            double updatedTokens = Math.min(capacity, currentTokens + tokensToAdd);

            bucket.setToken(updatedTokens);
            bucket.setRefilmillisec(now);
            rateLimiterRepo.save(bucket);
        }
    }
}