package com.pacsonmusicschool.backend.scheduling.review;

import com.pacsonmusicschool.backend.scheduling.review.DTOs.ReviewResponseDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface ReviewMapper {
    @Mapping(source = "teacher.id", target = "teacherId")
    @Mapping(source = "enrollment.id", target = "enrollmentId")
    ReviewResponseDTO toResponseDTO(Review review);
}
