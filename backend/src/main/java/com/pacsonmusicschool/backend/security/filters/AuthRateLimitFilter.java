package com.pacsonmusicschool.backend.security.filters;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Simple fixed-window rate limiter for the auth endpoints (login, refresh)
 * to slow down brute-force attempts. In-memory, tracked per client IP.
 * Configure with app.auth.ratelimit.max and app.auth.ratelimit.window-seconds.
 */
@Component
public class AuthRateLimitFilter extends OncePerRequestFilter {

    private static final String LOGIN_PATH = "/api/v1/auth/login";
    private static final String REFRESH_PATH = "/api/v1/auth/refresh";

    private final Map<String, Window> windows = new ConcurrentHashMap<>();

    @Value("${app.auth.ratelimit.max:10}")
    private int maxRequests;

    @Value("${app.auth.ratelimit.window-seconds:60}")
    private long windowSeconds;

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String uri = request.getRequestURI();
        boolean isAuthEndpoint = LOGIN_PATH.equals(uri) || REFRESH_PATH.equals(uri);
        return !("POST".equals(request.getMethod()) && isAuthEndpoint);
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {

        String key = request.getRemoteAddr() + "|" + request.getRequestURI();
        long now = System.currentTimeMillis();
        long windowMillis = windowSeconds * 1000;
        AtomicBoolean limited = new AtomicBoolean(false);

        windows.compute(key, (k, window) -> {
            if (window == null || window.resetAt <= now) {
                window = new Window(now + windowMillis);
            }
            if (window.count >= maxRequests) {
                limited.set(true);
                return window;
            }
            window.count++;
            return window;
        });

        // Prevent unbounded growth of the map.
        if (windows.size() > 10_000) {
            windows.entrySet().removeIf(entry -> entry.getValue().resetAt <= now);
        }

        if (limited.get()) {
            response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
            response.setHeader("Retry-After", String.valueOf(windowSeconds));
            response.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
            response.getWriter().write(
                    "{\"detail\":\"Too many attempts, please try again later.\",\"code\":\"RATE_LIMITED\"}");
            return;
        }

        filterChain.doFilter(request, response);
    }

    private static final class Window {
        private final long resetAt;
        private int count;

        private Window(long resetAt) {
            this.resetAt = resetAt;
        }
    }
}
