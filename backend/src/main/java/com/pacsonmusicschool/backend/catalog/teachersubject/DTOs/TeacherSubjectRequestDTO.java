package com.pacsonmusicschool.backend.catalog.teachersubject.DTOs;

import com.pacsonmusicschool.backend.catalog.teachersubject.TeacherRole;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class TeacherSubjectRequestDTO {
    @NotNull
    private Long teacherId;
    @NotNull
    private Long subjectId;
    private TeacherRole teacherRole;
    private String videoUrl;
}
