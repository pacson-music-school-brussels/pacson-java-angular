package com.pacsonmusicschool.backend.user.account.DTOs;
import lombok.Data;

import java.time.Instant;

@Data
public class AccountBaseDTO {
    private Long id;
    private String firstName;
    private String lastName;
    private String email;
    private Instant emailVerifiedAt;
    private String telephone;
    private String profileUrl;
    private String role;
    private Boolean active;
    private Instant createdAt;
    private Instant updatedAt;
    private Instant lastLoginAt;
    private Instant anonymizedAt;
    private Instant privacyPolicyAcceptedAt;
    private String privacyPolicyVersion;
}
