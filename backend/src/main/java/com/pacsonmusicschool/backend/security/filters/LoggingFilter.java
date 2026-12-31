package com.pacsonmusicschool.backend.security.filters;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Slf4j
@Component
public class LoggingFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            @NonNull HttpServletResponse response,
            FilterChain chain
    ) throws ServletException, IOException {
        log.debug("REQUEST ARRIVED: {} {}", request.getMethod(), request.getRequestURI());
        chain.doFilter(request, response);
        log.debug("RESPONSE SENT: {}", request.getRequestURI());
    }
}
