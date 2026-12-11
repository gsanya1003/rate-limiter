package com.example.rate_limiter.config;

import com.example.rate_limiter.service.RedisAuthService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class BearerTokenFilter extends OncePerRequestFilter {


            public static final String USER_ID_ATTR = "authenticatedUserId";
            private final RedisAuthService authService;

            public BearerTokenFilter(RedisAuthService authService) {
                this.authService = authService;
            }

            @Override
            protected boolean shouldNotFilter(HttpServletRequest request) {
                String path = request.getRequestURI();
                return path.startsWith("/auth/");
            }

            @Override
            protected void doFilterInternal(
                    HttpServletRequest request,
                    HttpServletResponse response,
                    FilterChain filterChain) throws ServletException, IOException {

                String header = request.getHeader("Authorization");
                if (header == null || !header.startsWith("Bearer ")) {
                    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    response.setContentType("application/json");
                    response.getWriter().write("{\"error\":\"Missing or invalid Authorization header\"}");
                    return;
                }

                String token = header.substring(7).trim();
                try {
                    String userId = authService.verifyAndExtractUserId(token);
                    request.setAttribute(USER_ID_ATTR, userId);
                    filterChain.doFilter(request, response);
                } catch (SecurityException | IllegalArgumentException ex) {
                    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    response.setContentType("application/json");
                    response.getWriter().write("{\"error\":\"Invalid or expired token\"}");


        }
    }
}
