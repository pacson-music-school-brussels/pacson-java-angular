package com.pacsonmusicschool.backend.catalog.teachersubject.DTOs;

import com.pacsonmusicschool.backend.catalog.teachersubject.TeacherRole;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class TeacherSubjectUpdateDTO {
    @NotNull
    private Long id;
    private Long teacherId;
    private Long subjectId;
    private TeacherRole teacherRole;
    private String videoUrl;
}
