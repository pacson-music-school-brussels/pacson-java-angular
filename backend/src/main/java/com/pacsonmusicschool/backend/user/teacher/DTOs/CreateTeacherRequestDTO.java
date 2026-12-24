package com.pacsonmusicschool.backend.user.teacher.DTOs;

import jakarta.validation.constraints.NotNull;

public record CreateTeacherRequestDTO(

    @NotNull
    Long accountId,

    String bio
    
) {
}
