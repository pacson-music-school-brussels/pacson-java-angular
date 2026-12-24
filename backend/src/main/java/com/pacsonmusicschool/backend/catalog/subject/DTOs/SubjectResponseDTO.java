package com.pacsonmusicschool.backend.catalog.subject.DTOs;

import lombok.Data;

@Data
public class SubjectResponseDTO {
    private Long id;
    private String name;
    private String description;
    private String requiredRoomName;
    private Long requiredRoomId;
    private Boolean active;
}
