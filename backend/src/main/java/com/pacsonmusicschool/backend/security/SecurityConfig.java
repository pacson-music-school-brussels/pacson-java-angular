package com.pacsonmusicschool.backend.security;

import com.pacsonmusicschool.backend.security.filters.AuthRateLimitFilter;
import com.pacsonmusicschool.backend.security.filters.JwtAuthenticationFilter;
import com.pacsonmusicschool.backend.security.filters.LoggingFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtFilter;
    private final LoggingFilter loggingFilter;
    private final AuthRateLimitFilter authRateLimitFilter;

    @Value("${app.corsconfig.url}")
    private String corsConfigURL;

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(List.of(corsConfigURL));
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("Authorization", "Content-Type", "Accept"));
        // Bearer-token auth only: no cookies are used, so credentials must not be allowed.
        configuration.setAllowCredentials(false);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity httpSecurity) {
        return httpSecurity
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/swagger-ui/**").permitAll()
                        .requestMatchers("/v3/api-docs/**").permitAll()

                        // TODO remove when we will write secured endpoints
                        // You can uncomment this will authorise every request you test regardless
                        // what the other requestMatcher are suppose to do
                        .requestMatchers("/api/v1/**").permitAll()
                        // remove when we will write secured endpoints

                        // AUTH
                        .requestMatchers(HttpMethod.POST, "/api/v1/auth/login").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/v1/auth/logout").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/v1/auth/refresh").permitAll()

                        // TBE
                        .requestMatchers(HttpMethod.GET, "/api/v1/tbe").hasAuthority("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/v1/tbe/me").authenticated()
                        .requestMatchers(HttpMethod.GET, "/api/v1/tbe/{id}").hasAuthority("ADMIN")

                        // ACCOUNT
                        .requestMatchers(HttpMethod.GET, "/api/v1/account").hasAuthority("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/v1/account/me").authenticated()
                        .requestMatchers(HttpMethod.GET, "/api/v1/account/{id}").hasAuthority("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/v1/account/active").hasAuthority("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/v1/account/inactive").hasAuthority("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/v1/account").authenticated()
                        .requestMatchers(HttpMethod.PUT, "/api/v1/account/{id}").authenticated()
                        .requestMatchers(HttpMethod.DELETE, "/api/v1/account/{id}").authenticated()
                        .requestMatchers(HttpMethod.PATCH, "/api/v1/account/{id}").authenticated()

                        // SUBJECT
                        .requestMatchers(HttpMethod.GET, "/api/v1/subject").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/v1/subject/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/v1/subject").permitAll()
                        .requestMatchers(HttpMethod.PUT, "/api/v1/subject/**").permitAll()
                        .requestMatchers(HttpMethod.PATCH, "/api/v1/subject/**").permitAll()

                        // ROOM
                        .requestMatchers(HttpMethod.GET, "/api/v1/room").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/v1/room/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/v1/room").permitAll()
                        .requestMatchers(HttpMethod.PATCH, "/api/v1/room").permitAll()
                        .requestMatchers(HttpMethod.PATCH, "/api/v1/room/**").permitAll()

                        // Everything else requires authentication.
                        .anyRequest().authenticated())
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)
                .addFilterBefore(loggingFilter, JwtAuthenticationFilter.class)
                .addFilterBefore(authRateLimitFilter, JwtAuthenticationFilter.class)
                .build();
    }
}
