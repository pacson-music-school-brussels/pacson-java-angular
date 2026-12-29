package com.pacsonmusicschool.backend.catalog.teachersubject;

import com.pacsonmusicschool.backend.catalog.teachersubject.DTOs.TeacherSubjectResponseDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface TeacherSubjectMapper {
    @Mapping(source = "subject.id", target="subjectId")
    @Mapping(source = "subject.name", target="subjectName")
    @Mapping(source = "teacher.id", target="teacherId")
    @Mapping(source = "teacher.account.lastName", target="teacherName")
    @Mapping(source = "teacher.account.active", target="active")
    @Mapping(source = "role", target="teacherRole")
    TeacherSubjectResponseDTO toResponseDTO(TeacherSubject ts);
}
