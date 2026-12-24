package com.pacsonmusicschool.backend.security;

import com.pacsonmusicschool.backend.auth.refreshToken.RefreshToken;
import com.pacsonmusicschool.backend.auth.refreshToken.RefreshTokenRepository;
import com.pacsonmusicschool.backend.user.account.Account;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Date;
import java.util.Map;

@Component
public class JwtUtils {

   @Autowired
   private RefreshTokenRepository refreshTokenRepository;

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
       return generateToken(account, accessExpiration);
   }

   public String generateRefreshToken(Account account) {
       return generateToken(account, refreshExpiration);
   }

   public boolean isValid(String token) {
       Date tokenExpiration = parse(token).getPayload().getExpiration();
       return tokenExpiration.after(new Date());
   }

   public String getSubject(String token) {
       Claims body = parse(token).getPayload();
       return body.getSubject();
   }

   private SecretKey getSigningKey() {
       byte[] keyBites = secretKey.getBytes();
       return Keys.hmacShaKeyFor(keyBites);
   }

   private String generateToken(Account account, long expiration) {
       Map<String, Object> claims = getClaims(account);
       String subject = account.getEmail();

       return Jwts.builder()
               .claims(claims)
               .subject(subject)
               .issuedAt(new Date(System.currentTimeMillis()))
               .expiration(new Date(System.currentTimeMillis() + expiration))
               .signWith(getSigningKey(), Jwts.SIG.HS256)
               .compact();
   }

   public void saveRefreshToken(Account account, String token) {
       RefreshToken refreshToken = new RefreshToken();
       refreshToken.setAccount(account);
       refreshToken.setToken(token);
       refreshToken.setExpiresAt(Instant.now().plusMillis(refreshExpiration)); // 7 jours
       refreshToken.setRevoked(false);
       refreshTokenRepository.save(refreshToken);
   }

   private Map<String, Object> getClaims(Account account){
       return Map.of(
               "accountId", account.getId(),
               "role", account.getRole()
       );
   }
}
