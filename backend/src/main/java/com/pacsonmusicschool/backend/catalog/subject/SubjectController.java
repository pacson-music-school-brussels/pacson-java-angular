package com.pacsonmusicschool.backend.catalog.subject;

import com.pacsonmusicschool.backend.catalog.subject.DTOs.SubjectRequestDTO;
import com.pacsonmusicschool.backend.catalog.subject.DTOs.SubjectResponseDTO;
import com.pacsonmusicschool.backend.catalog.subject.DTOs.SubjectUpdateDTO;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/subject")
public class SubjectController {

    private final SubjectService service;

    public SubjectController(SubjectService service) {
        this.service = service;
    }

    // GET ALL SUBJECTS
    @GetMapping
    public ResponseEntity<List<SubjectResponseDTO>> findAllSubjects() {
        List<SubjectResponseDTO> subjects = service.findAllSubjects();
        return ResponseEntity.ok().body(subjects);
    }

    // GET SUBJECT BY ID (id)
    @GetMapping("/{id}")
    public ResponseEntity<SubjectResponseDTO> findSubjectById(@PathVariable Long id) {
        SubjectResponseDTO subject = service.findSubjectById(id);
        return ResponseEntity.ok().body(subject);
    }

    // GET SUBJECT BY NAME
    @GetMapping()
    public ResponseEntity<SubjectResponseDTO> findSubjectById(@RequestParam String name) {
        SubjectResponseDTO subject = service.findSubjectByName(name);
        return ResponseEntity.ok().body(subject);
    }

    // CREATE SUBJECT (object)
    @PostMapping()
    public ResponseEntity<SubjectResponseDTO> createSubject(@Valid @RequestBody SubjectRequestDTO subjectDTO) {
        SubjectResponseDTO newSubject = service.createSubject(subjectDTO);
        return ResponseEntity.created(URI.create("/api/v1/subject/" + newSubject.getId())).body(newSubject);
    }

    // UPDATE SUBJECT (object)
    @PutMapping()
    public ResponseEntity<SubjectResponseDTO> updateSubject(@Valid @RequestBody SubjectUpdateDTO subject) {
        SubjectResponseDTO updatedSubject = service.updateSubject(subject);
        return ResponseEntity.ok().body(updatedSubject);
    }

    // ACTIVE / INACTIVE
    @PatchMapping()
    ResponseEntity<SubjectResponseDTO> switchSubjectActive(@RequestParam Long id, @RequestParam Boolean active) {
        SubjectResponseDTO subject = service.switchSubjectActive(id, active);
        return ResponseEntity.ok().body(subject);
    }
}
