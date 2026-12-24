package com.pacsonmusicschool.backend.auth.refreshToken;

import com.pacsonmusicschool.backend.user.account.Account;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {
    Optional<RefreshToken> findByToken(String token);
    void deleteByAccount(Account account);
    void deleteByToken(String token);
}
