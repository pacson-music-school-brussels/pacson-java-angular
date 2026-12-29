package com.pacsonmusicschool.backend.policy.schoolsetting;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record SchoolSettingUpdateDTO(
    @NotNull
    @Min(0)
    Integer value
) {

}
