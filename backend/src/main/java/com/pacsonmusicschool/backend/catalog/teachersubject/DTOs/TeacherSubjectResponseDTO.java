package com.pacsonmusicschool.backend.catalog.teachersubject.DTOs;

import com.pacsonmusicschool.backend.catalog.teachersubject.TeacherRole;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class TeacherSubjectResponseDTO {
    @NotNull
    private Long id;
    @NotBlank
    private String teacherName;
    @NotNull
    private Long teacherId;
    private Boolean active;
    @NotBlank
    private String subjectName;
    @NotNull
    private Long subjectId;
    @NotNull
    private TeacherRole teacherRole;
    private String videoUrl;
}
