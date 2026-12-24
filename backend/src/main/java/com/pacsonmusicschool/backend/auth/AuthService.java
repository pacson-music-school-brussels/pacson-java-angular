package com.pacsonmusicschool.backend.auth;

import com.pacsonmusicschool.backend.auth.DTOs.LoginRequestDTO;
import com.pacsonmusicschool.backend.auth.DTOs.LoginResponseDTO;
import com.pacsonmusicschool.backend.auth.refreshToken.RefreshToken;
import com.pacsonmusicschool.backend.auth.refreshToken.RefreshTokenRepository;
import com.pacsonmusicschool.backend.common.exception.BadCredentialsException;
import com.pacsonmusicschool.backend.common.exception.BadTokenException;
import com.pacsonmusicschool.backend.common.exception.NotFoundException;
import com.pacsonmusicschool.backend.common.exception.builder.ErrorCode;
import com.pacsonmusicschool.backend.security.JwtUtils;
import com.pacsonmusicschool.backend.user.account.Account;
import com.pacsonmusicschool.backend.user.account.AccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AccountRepository accountRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;
    private final RefreshTokenRepository refreshTokenRepository;

    public LoginResponseDTO login(LoginRequestDTO loginRequestDTO) throws BadCredentialsException {
        Account account = accountRepository.findByEmail(loginRequestDTO.getEmail())
                .orElseThrow(() -> new NotFoundException(ErrorCode.EMAIL_NOT_FOUND,
                        "No account:" + loginRequestDTO.getEmail()));

        if (!passwordEncoder.matches(loginRequestDTO.getPassword(), account.getPassword())) {
            throw new BadCredentialsException();
        }

        String accessToken = jwtUtils.generateAccessToken(account);
        String refreshToken = jwtUtils.generateRefreshToken(account);

        jwtUtils.saveRefreshToken(account, refreshToken);

        return new LoginResponseDTO(accessToken, refreshToken);
    }

    public LoginResponseDTO refreshAccessToken(String refreshToken) {
        RefreshToken refreshTokenEntity = refreshTokenRepository.findByToken(refreshToken)
                .orElseThrow(() -> new BadTokenException());

        if (!isRefreshTokenValid(refreshTokenEntity)) {
            throw new BadTokenException();
        }

        Account account = accountRepository.findById(refreshTokenEntity.getAccount().getId())
                .orElseThrow(() -> new NotFoundException(ErrorCode.ACCOUNT_NOT_FOUND,
                        "Account not found at id : " + refreshTokenEntity.getAccount().getId()));

        String newAccessToken = jwtUtils.generateAccessToken(account);
        String newRefreshToken = rotate(refreshToken, account);

        jwtUtils.saveRefreshToken(account, newRefreshToken);

        return new LoginResponseDTO(newAccessToken, newRefreshToken);
    }

    public void revokeByToken(String rawToken) {
        refreshTokenRepository.findByToken(rawToken)
                .ifPresent(token -> {
                    token.setRevoked(true);
                    refreshTokenRepository.save(token);
                });
    }

    private boolean isRefreshTokenValid(RefreshToken refreshToken) {
        return !refreshToken.isRevoked() &&
                refreshToken.getExpiresAt().isAfter(Instant.now());
    }

    private String rotate(String oldRawToken, Account account) {
        revokeByToken(oldRawToken);
        return jwtUtils.generateRefreshToken(account);
    }

    private void revoke(Account account) {
        refreshTokenRepository.deleteByAccount(account);
    }

    public void logout(String token) {
        revokeByToken(token);
    }

}
