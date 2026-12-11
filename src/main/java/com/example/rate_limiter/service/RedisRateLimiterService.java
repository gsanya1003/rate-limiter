package com.example.rate_limiter.service;

import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;

@Service
public class RedisRateLimiterService {

    private static final String TOKEN_BUCKET_LUA = """
            local key = KEYS[1]
            local capacity = tonumber(ARGV[1])
            local refill_per_sec = tonumber(ARGV[2])
            local now_ms = tonumber(ARGV[3])
            local ttl_sec = tonumber(ARGV[4])

            local data = redis.call('HMGET', key, 'tokens', 'lastRefill')
            local tokens = tonumber(data[1])
            local last_refill = tonumber(data[2])

            if tokens == nil or last_refill == nil then
                tokens = capacity
                last_refill = now_ms
            else
                local elapsed_ms = math.max(0, now_ms - last_refill)
                local refilled = (elapsed_ms / 1000.0) * refill_per_sec
                tokens = math.min(capacity, tokens + refilled)
                last_refill = now_ms
            end

            local allowed = 0
            if tokens >= 1.0 then
                tokens = tokens - 1.0
                allowed = 1
            end

            redis.call('HMSET', key, 'tokens', tostring(tokens), 'lastRefill', tostring(last_refill))
            redis.call('EXPIRE', key, ttl_sec)
            return allowed
            """;

    private final StringRedisTemplate redis;
    private final DefaultRedisScript<Long> script;
    private final double capacity;
    private final double refillPerSec;
    private final long ttlSeconds;

    public RedisRateLimiterService(
            StringRedisTemplate redis,
            @Value("${app.rate-limiter.capacity:20}") double capacity,
            @Value("${app.rate-limiter.refill-per-sec:10}") double refillPerSec,
            @Value("${app.rate-limiter.ttl-seconds:120}") long ttlSeconds) {
        this.redis = redis;
        this.capacity = capacity;
        this.refillPerSec = refillPerSec;
        this.ttlSeconds = ttlSeconds;
        this.script = new DefaultRedisScript<>();
        this.script.setScriptText(TOKEN_BUCKET_LUA);
        this.script.setResultType(Long.class);
    }

    public boolean allowRequest(String userId) {
        String key = "rl:" + userId;
        long nowMs = System.currentTimeMillis();
        Long result = redis.execute(
                script,
                List.of(key),
                String.valueOf(capacity),
                String.valueOf(refillPerSec),
                String.valueOf(nowMs),
                String.valueOf(ttlSeconds)
        );
        return result != null && result == 1L;
    }
}