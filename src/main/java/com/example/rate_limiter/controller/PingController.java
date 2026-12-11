/*package com.example.rate_limiter.controller;

import ch.qos.logback.core.subst.Token;
import com.example.rate_limiter.service.RateLimiterService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/pingv1/")
public class PingController {


    private final RateLimiterService rateLimiterService;

    public PingController(RateLimiterService rateLimiterService) {
        this.rateLimiterService = rateLimiterService;
    }
    @GetMapping("/tokens/")
    public ResponseEntity getTokens(@RequestParam("uuid") String userId, @RequestParam("firstName") String firstName, @RequestParam("lastName") String lastName){
        boolean allowed = rateLimiterService.allowRequest(userId, firstName, lastName);
        if(!allowed)
        {
            return ResponseEntity
                    .status(HttpStatus.TOO_MANY_REQUESTS)
                    .header("Retry-After", "1")
                    .body(Map.of(
                            "error", "Too Many Requests",
                            "message", "Rate limit exceeded or invalid/missing X-User-Id."
                    ));
        }

        return ResponseEntity.ok(Map.of(
                "status", "ok",
                "message", "Request allowed"
        ));
    }*/

package com.example.rate_limiter.controller;

import com.example.rate_limiter.config.BearerTokenFilter;
import com.example.rate_limiter.service.RedisRateLimiterService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/pingv1/tokens")
public class PingController {

    private final RedisRateLimiterService rateLimiterService;

    public PingController(RedisRateLimiterService rateLimiterService) {
        this.rateLimiterService = rateLimiterService;
    }

    @GetMapping("/")
    public ResponseEntity ping(HttpServletRequest request) {
        String userId = (String) request.getAttribute(BearerTokenFilter.USER_ID_ATTR);
        if (userId == null || userId.isBlank()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Missing authenticated user"));
        }

        boolean allowed = rateLimiterService.allowRequest(userId);
        if (!allowed) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                    .body(Map.of(
                            "status", "rate_limited",
                            "message", "Too many requests"
                    ));
        }

        return ResponseEntity.ok(Map.of(
                "status", "ok",
                "userId", userId
        ));
    }
}



