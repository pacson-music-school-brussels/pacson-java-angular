package com.pacsonmusicschool.backend.security.filters;

import com.pacsonmusicschool.backend.common.exception.BadTokenException;
import com.pacsonmusicschool.backend.security.JwtUtils;
import com.pacsonmusicschool.backend.user.account.Account;
import com.pacsonmusicschool.backend.user.account.AccountRepository;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtils jwtUtils;
    private final AccountRepository accountRepository;

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        // Auth endpoints handle their own tokens (login, logout, refresh):
        // no Bearer token parsing here, so an expired access token can never
        // break the refresh flow.
        return request.getRequestURI().startsWith("/api/v1/auth/");
    }

    @Override
    public void doFilterInternal(
            HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {

        String header = request.getHeader("Authorization");

        if (header != null && header.startsWith("Bearer ")) {
            String token = header.substring(7);
            try {
                if (JwtUtils.TYPE_ACCESS.equals(jwtUtils.getTokenType(token))) {
                    String email = jwtUtils.getSubject(token);
                    accountRepository.findByEmail(email).ifPresent(this::authenticate);
                }
            } catch (JwtException | IllegalArgumentException e) {
                throw new BadTokenException();
            }
        }
        filterChain.doFilter(request, response);
    }

    private void authenticate(Account account) {
        if (!account.getActive()) {
            return;
        }
        SimpleGrantedAuthority authority = new SimpleGrantedAuthority(account.getRole().name());

        UsernamePasswordAuthenticationToken authenticationToken
                = new UsernamePasswordAuthenticationToken(
                account,
                null,
                List.of(authority)
        );
        SecurityContextHolder.getContext().setAuthentication(authenticationToken);
    }
}
