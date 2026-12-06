package com.example.rate_limiter.controller;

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
    }
}


