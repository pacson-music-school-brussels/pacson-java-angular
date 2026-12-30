package com.pacsonmusicschool.backend.scheduling.review.DTOs;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ReviewResponseDTO {
    private Long id;
    private Long teacherId;
    private Long enrollmentId;
    private String body;
}
