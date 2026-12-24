package com.pacsonmusicschool.backend.catalog.subject.DTOs;

import lombok.Data;

@Data
public class SubjectDTO {
    private Long id;
    private String name;
    private String description;
    private Long requiredRoom; // retrieve room id.
}
