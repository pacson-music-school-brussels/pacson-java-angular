package com.pacsonmusicschool.backend.catalog.subject;

import com.pacsonmusicschool.backend.catalog.subject.DTOs.SubjectResponseDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface SubjectMapper {
    @Mapping(source = "requiredRoom.name", target="requiredRoomName")
    @Mapping(source = "requiredRoom.id", target="requiredRoomId")
    SubjectResponseDTO toResponseDTO(Subject subject);
}
