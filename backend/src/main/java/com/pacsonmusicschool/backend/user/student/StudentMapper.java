package com.pacsonmusicschool.backend.user.student;

import org.mapstruct.MappingConstants;

import org.mapstruct.Mapper;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface StudentMapper {

    StudentResponseDTO toDTO(Student student);

}
