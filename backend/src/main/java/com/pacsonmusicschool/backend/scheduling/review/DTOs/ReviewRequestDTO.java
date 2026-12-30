package com.pacsonmusicschool.backend.scheduling.review.DTOs;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ReviewRequestDTO {
    @NotNull
    private Long teacherId;
    @NotNull
    private Long enrollmentId;
    @NotBlank
    private String body;
}
