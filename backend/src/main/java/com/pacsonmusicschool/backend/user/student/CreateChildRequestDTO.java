package com.pacsonmusicschool.backend.user.student;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateChildRequestDTO(

    @NotBlank
    @Size(max = 100)
    String firstName, 

    @NotBlank
    @Size(max = 100)
    String lastName
) {
}
