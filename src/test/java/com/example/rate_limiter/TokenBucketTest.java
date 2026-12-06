/*package com.example.rate_limiter;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.*;

class TokenBucketTest {

    private MutableClock clock;
    private TokenBucket bucket;

    @BeforeEach
    void setUp() {
        clock = new MutableClock(Instant.parse("2026-11-23T00:00:00Z").toEpochMilli());
        // Capacity = 25, Refill = 5 tokens/sec
        bucket = new TokenBucket(25, 5, clock);
    }

    @Test
    void shouldAllowInitialBurstUpToCapacityAndRejectExcess() {
        for (int i = 0; i < 25; i++) {
            assertTrue(bucket.tokensConsume(1), "Request " + (i + 1) + " should be allowed");
        }
        assertFalse(bucket.tokensConsume(1), "26th immediate request should be rejected");
    }

    @Test
    void shouldRefillTokensOverElapsedTime() {
        // Drain all 25 tokens
        for (int i = 0; i < 25; i++) {
           // System.out.printf("Refilled: tokens=%.2f, lastRefillMillis=%d%n", availableTokens, refilmilisecond);
            assertTrue(bucket.tokensConsume(1));
        }
        assertFalse(bucket.tokensConsume(1));

        // Advance 2 seconds -> at 5 tokens/sec, 10 tokens should be earned
        clock.advanceMillis(2000);

        for (int i = 0; i < 10; i++) {
           // System.out.printf("Refilled: tokens=%.2f, lastRefillMillis=%d%n", availableTokens, refilmilisecond);
            assertTrue(bucket.tokensConsume(1), "Refilled token " + (i + 1) + " should be available");
        }
        assertFalse(bucket.tokensConsume(1), "11th request should be rejected after using 10 refilled tokens");
    }

    @Test
    void shouldCapRefilledTokensAtCapacity() {
        // Consume 5 tokens so 20 remain
        assertTrue(bucket.tokensConsume(5));

        // Advance 60 seconds -> 300 tokens earned, but capped at capacity 25
        clock.advanceMillis(60_000);

        for (int i = 0; i < 25; i++) {
            assertTrue(bucket.tokensConsume(1), "Should have at most capacity (25) tokens available");
        }
        assertFalse(bucket.tokensConsume(1), "Should not exceed capacity even after long idle time");
    }

    @Test
    void shouldSupportSubSecondRefillMath() {
        // Drain all 25 tokens
        for (int i = 0; i < 25; i++) {
            assertTrue(bucket.tokensConsume(1));
        }

        // Advance 600 ms -> 0.6s * 5 tokens/sec = 3.0 tokens
        clock.advanceMillis(600);

        assertTrue(bucket.tokensConsume(3));
        assertFalse(bucket.tokensConsume(0.1));
    }

    @Test
    void shouldThrowOnInvalidConstructorOrConsumeArguments() {
        assertThrows(IllegalArgumentException.class, () -> new TokenBucket(0, 5, clock));
        assertThrows(IllegalArgumentException.class, () -> new TokenBucket(25, -1, clock));
        assertThrows(IllegalArgumentException.class, () -> bucket.tokensConsume(0));
        assertThrows(IllegalArgumentException.class, () -> bucket.tokensConsume(-2));
    }

    /**
     * Test Clock implementation allowing deterministic time jumps in unit tests.
     */
    /*static class MutableClock extends Clock {
        private final AtomicLong millis;

        MutableClock(long initialMillis) {
            this.millis = new AtomicLong(initialMillis);
        }

        void advanceMillis(long deltaMillis) {
            if (deltaMillis < 0) {
                throw new IllegalArgumentException("deltaMillis must be non-negative");
            }
            millis.addAndGet(deltaMillis);
        }

        @Override
        public ZoneOffset getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return Instant.ofEpochMilli(millis.get());
        }

        @Override
        public long millis() {
            return millis.get();
        }
    }
}*/