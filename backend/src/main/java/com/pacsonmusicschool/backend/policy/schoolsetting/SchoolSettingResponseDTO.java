package com.pacsonmusicschool.backend.policy.schoolsetting;

import java.time.Instant;

public record SchoolSettingResponseDTO(
    String key,
    int value,
    String description,
    Instant updatedAt
) {
} 