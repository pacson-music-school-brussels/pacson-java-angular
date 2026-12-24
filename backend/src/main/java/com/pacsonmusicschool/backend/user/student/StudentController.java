package com.pacsonmusicschool.backend.user.student;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/student/students")    
@RequiredArgsConstructor

public class StudentController {

    private final StudentService studentService;

    @GetMapping
    public List<StudentResponseDTO> list(@RequestHeader("X-Account-Id") Long accountId) {
        return studentService.findStudentsByAccountId(accountId);
    }


}
