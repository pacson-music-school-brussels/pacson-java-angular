package com.pacsonmusicschool.backend.user.student;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/students")    
@RequiredArgsConstructor

public class StudentController {

    private final StudentService studentService;

    //GET /api/v1/students (list the logged-in account's students)
    @GetMapping
    public List<StudentResponseDTO> list(@RequestHeader("X-Account-Id") Long accountId) {
        return studentService.findStudentsByAccountId(accountId);
    }

    //GET /api/v1/students/{id}
    @GetMapping ("/{id}")
    public StudentResponseDTO get(@RequestHeader("X-Account-Id") Long accountId, @PathVariable Long id) {
        return studentService.findStudentById(accountId, id);
    }

    //POST api/v1/students (create a child)
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public StudentResponseDTO createChild(@RequestHeader("X-Account-Id") Long accountId, @Valid @RequestBody CreateChildRequestDTO request) {
        return studentService.createChildStudent(accountId, request);
    }

    //PATCH api/v1/students/{id} (update student)
    @PatchMapping("/{id}")
    public StudentResponseDTO update(@RequestHeader("X-Account-Id") Long accountId, @PathVariable Long id, @Valid @RequestBody StudentUpdateRequestDTO request) {
        return studentService.updateStudent(accountId, id, request);
    }

    //POST api/v1/students/{id}/reactivate (reactivate student)
    @PostMapping("/{id}/reactivate")
    public StudentResponseDTO reactivate(@RequestHeader("X-Account-Id") Long accountId, @PathVariable Long id) {
        return studentService.reactivateStudent(accountId, id);
    }

}
