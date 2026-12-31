package com.pacsonmusicschool.backend.security;

import com.pacsonmusicschool.backend.auth.refreshToken.RefreshToken;
import com.pacsonmusicschool.backend.auth.refreshToken.RefreshTokenHasher;
import com.pacsonmusicschool.backend.auth.refreshToken.RefreshTokenRepository;
import com.pacsonmusicschool.backend.user.account.Account;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Date;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class JwtUtils {

    public static final String TYPE_ACCESS = "access";
    public static final String TYPE_REFRESH = "refresh";
    private final RefreshTokenHasher refreshTokenHasher;
    private final RefreshTokenRepository refreshTokenRepository;

    @Value("${app.jwt.secret}")
    String secretKey;

    @Value("${app.jwt.access.token}")
    long accessExpiration;

    @Value("${app.jwt.refresh.token}")
    long refreshExpiration;

    private Jws<Claims> parse(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token);
    }

    public String generateAccessToken(Account account) {
        return generateToken(account, TYPE_ACCESS, accessExpiration);
    }

    public String generateRefreshToken(Account account) {
        return generateToken(account, TYPE_REFRESH, refreshExpiration);
    }

    private Claims getTokenBody(String token) {
        return parse(token).getPayload();
    }

    public String getSubject(String token) {
        return getTokenBody(token).getSubject();
    }

    public String getTokenType(String token) {
        return getTokenBody(token).get("tokenType").toString();
    }

    private SecretKey getSigningKey() {
        byte[] keyBytes = secretKey.getBytes();
        return Keys.hmacShaKeyFor(keyBytes);
    }

    private String generateToken(Account account, String tokenType, long expiration) {
        Map<String, Object> claims = getClaims(account, tokenType);
        String subject = account.getEmail();

        return Jwts.builder()
                .claims(claims)
                .subject(subject)
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(getSigningKey(), Jwts.SIG.HS256)
                .compact();
    }

    public void saveRefreshToken(Account account, String rawToken) {
        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setAccount(account);
        // Only the hash is stored, never the usable token itself.
        refreshToken.setToken(refreshTokenHasher.hash(rawToken));
        refreshToken.setExpiresAt(Instant.now().plusMillis(refreshExpiration));
        refreshToken.setRevoked(false);
        refreshTokenRepository.save(refreshToken);
    }

    private Map<String, Object> getClaims(Account account, String tokenType) {
        return Map.of(
                "accountId", account.getId(),
                "role", account.getRole(),
                "tokenType", tokenType);
    }
}
