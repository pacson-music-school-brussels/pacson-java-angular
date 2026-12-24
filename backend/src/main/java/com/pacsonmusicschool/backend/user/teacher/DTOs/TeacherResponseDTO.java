package com.pacsonmusicschool.backend.user.teacher.DTOs;

import java.time.Instant;

public record TeacherResponseDTO(
    
    Long id,
    Long accountId,
    String firstName,
    String lastName,
    String email,
    String bio,
    Instant profileConsentAt,
    boolean active
) {

}
