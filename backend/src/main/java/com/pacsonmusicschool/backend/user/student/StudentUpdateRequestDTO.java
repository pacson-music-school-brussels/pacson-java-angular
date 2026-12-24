package com.pacsonmusicschool.backend.user.student;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record StudentUpdateRequestDTO(
    
    
    @Size(max = 100)
    @Pattern(regexp = ".*\\S.*", message = "First name must not be blank")
    String firstName, 

    
    @Size(max = 100)
    @Pattern(regexp = ".*\\S.*", message = "Last name must not be blank")
    String lastName
){
}
