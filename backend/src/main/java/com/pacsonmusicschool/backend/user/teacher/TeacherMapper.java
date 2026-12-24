package com.pacsonmusicschool.backend.user.teacher;

import org.springframework.stereotype.Component;

import com.pacsonmusicschool.backend.user.account.Account;
import com.pacsonmusicschool.backend.user.teacher.DTOs.TeacherResponseDTO;

@Component
public class TeacherMapper {

    public TeacherResponseDTO toDTO(Teacher teacher) {
        Account account = teacher.getAccount();
        return new TeacherResponseDTO(
            teacher.getId(),
            account.getId(),
            account.getFirstName(),
            account.getLastName(),
            account.getEmail(),
            teacher.getBio(),
            teacher.getProfileConsentAt(),
            teacher.isActive()
        );
    }
}
