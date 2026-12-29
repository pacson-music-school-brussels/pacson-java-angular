package com.pacsonmusicschool.backend.catalog.teachersubject;

import com.pacsonmusicschool.backend.catalog.teachersubject.DTOs.TeacherSubjectRequestDTO;
import com.pacsonmusicschool.backend.catalog.teachersubject.DTOs.TeacherSubjectResponseDTO;
import com.pacsonmusicschool.backend.catalog.teachersubject.DTOs.TeacherSubjectUpdateDTO;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/teacher-subject")
public class TeacherSubjectController {
    private final TeacherSubjectService service;

    public TeacherSubjectController(TeacherSubjectService service) {
        this.service = service;
    }

    // GET ALL TEACHER_SUBJECT
    @GetMapping
    public ResponseEntity<List<TeacherSubjectResponseDTO>> findAllSubjectTeacher() {
        List<TeacherSubjectResponseDTO> themes = service.findAllSubjectTeacher();
        return ResponseEntity.ok().body(themes);
    }

    // GET TEACHER_SUBJECT BY SUBJECT AND/OR TEACHER
    @GetMapping("/search")
    public List<TeacherSubjectResponseDTO> findSubjectTeacherBySubjectOrTeacher(@RequestParam(required = false) Long subjectId, @RequestParam(required = false) Long teacherId) {
        return service.findSubjectTeacherBySubjectOrTeacher( subjectId, teacherId);
    }


    // CREATE TEACHER_SUBJECT (object)
    @PostMapping()
    public ResponseEntity<TeacherSubjectResponseDTO> createTeacherSubject(@Valid @RequestBody TeacherSubjectRequestDTO subjectTeacherDTO) {
        TeacherSubjectResponseDTO newTS = service.createSubjectTeacher(subjectTeacherDTO);
        return ResponseEntity.created(URI.create("/api/v1/teacher-subject/" + newTS.getId())).body(newTS);
    }

    // UPDATE
    @PutMapping
    public ResponseEntity<TeacherSubjectResponseDTO> updateTeacherSubject(@Valid @RequestBody TeacherSubjectUpdateDTO subjectTeacherDTO) {
        TeacherSubjectResponseDTO updatedTS = service.updateSubjectTeacher(subjectTeacherDTO);
        return ResponseEntity.ok().body(updatedTS);
    }

    // SET VIDEO
    @PatchMapping("/{id}")
    ResponseEntity<TeacherSubjectResponseDTO> setTeacherSubjectVideo(@PathVariable Long id, @RequestParam String video_url) {
        TeacherSubjectResponseDTO updatedTS = service.setTeacherSubjectVideo(id, video_url);
        return ResponseEntity.ok().body(updatedTS);
    }

    // DELETE
    @DeleteMapping("/{id}")
    ResponseEntity<Void> deleteTeacherSubject(@PathVariable Long id) {
        service.deleteTeacherSubject(id);
        return ResponseEntity.noContent().build();
    }
}


