package com.pacsonmusicschool.backend.auth;

import com.pacsonmusicschool.backend.auth.DTOs.LoginRequestDTO;
import com.pacsonmusicschool.backend.auth.DTOs.LoginResponseDTO;
import com.pacsonmusicschool.backend.auth.refreshToken.RefreshToken;
import com.pacsonmusicschool.backend.auth.refreshToken.RefreshTokenHasher;
import com.pacsonmusicschool.backend.auth.refreshToken.RefreshTokenRepository;
import com.pacsonmusicschool.backend.common.exception.BadCredentialsException;
import com.pacsonmusicschool.backend.common.exception.BadTokenException;
import com.pacsonmusicschool.backend.common.exception.BusinessRuleException;
import com.pacsonmusicschool.backend.common.exception.NotFoundException;
import com.pacsonmusicschool.backend.common.exception.builder.ErrorCode;
import com.pacsonmusicschool.backend.security.JwtUtils;
import com.pacsonmusicschool.backend.user.account.Account;
import com.pacsonmusicschool.backend.user.account.AccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AccountRepository accountRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;
    private final RefreshTokenRepository refreshTokenRepository;
    private final RefreshTokenHasher refreshTokenHasher;

    public LoginResponseDTO login(LoginRequestDTO loginRequestDTO) {
        Account account = accountRepository.findByEmail(loginRequestDTO.getEmail())
                .orElseThrow(BadCredentialsException::new);

        if (!account.getActive()
                || !passwordEncoder.matches(loginRequestDTO.getPassword(), account.getPassword())
        ) {
            throw new BadCredentialsException();
        }

        String accessToken = jwtUtils.generateAccessToken(account);
        String refreshToken = jwtUtils.generateRefreshToken(account);

        jwtUtils.saveRefreshToken(account, refreshToken);

        return new LoginResponseDTO(accessToken, refreshToken);
    }

    @Transactional
    public LoginResponseDTO refreshAccessToken(String rawRefreshToken) {
        RefreshToken refreshTokenEntity = refreshTokenRepository
                .findByToken(refreshTokenHasher.hash(rawRefreshToken))
                .orElseThrow(BadTokenException::new);

        if (refreshTokenEntity.isRevoked()) {
            refreshTokenRepository.deleteByAccount(refreshTokenEntity.getAccount());
            throw new BadTokenException();
        }

        if (!refreshTokenEntity.getExpiresAt().isAfter(Instant.now())) {
            throw new BadTokenException();
        }

        Account account = accountRepository.findById(refreshTokenEntity.getAccount().getId())
                .orElseThrow(() -> new NotFoundException(ErrorCode.ACCOUNT_NOT_FOUND,
                        "Account not found at id : " + refreshTokenEntity.getAccount().getId()));

        if (!Boolean.TRUE.equals(account.getActive())) {
            throw new BusinessRuleException(ErrorCode.ACCOUNT_INACTIVE, "This account is inactive");
        }

        String newAccessToken = jwtUtils.generateAccessToken(account);
        String newRefreshToken = rotate(rawRefreshToken, account);

        jwtUtils.saveRefreshToken(account, newRefreshToken);

        return new LoginResponseDTO(newAccessToken, newRefreshToken);
    }

    @Transactional
    public void revokeByToken(String rawToken) {
        refreshTokenRepository.findByToken(refreshTokenHasher.hash(rawToken))
                .ifPresent(token -> {
                    token.setRevoked(true);
                    refreshTokenRepository.save(token);
                });
    }

    private String rotate(String oldRawToken, Account account) {
        revokeByToken(oldRawToken);
        return jwtUtils.generateRefreshToken(account);
    }

    @Transactional
    public void logout(String token) {
        revokeByToken(token);
    }
}
