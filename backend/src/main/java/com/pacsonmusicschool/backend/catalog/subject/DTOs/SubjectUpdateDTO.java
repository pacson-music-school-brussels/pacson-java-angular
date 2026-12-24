package com.pacsonmusicschool.backend.catalog.subject.DTOs;

import lombok.Data;

@Data
public class SubjectUpdateDTO {
    private Long id;
    private String name;
    private String description;
    private Long requiredRoomId;
    private String requiredRoomName;// retrieve room id.
}
