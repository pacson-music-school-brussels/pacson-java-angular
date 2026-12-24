package com.pacsonmusicschool.backend.catalog.subject;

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
/*
    // GET ALL SUBJECTS
    @GetMapping
    public ResponseEntity<List<Subject>> findAllSubjects() {
        List<Subject> subjects = service.findAllSubjects();
        return ResponseEntity.ok().body(subjects);
    }

    // GET SUBJECT BY ID (id)
    @GetMapping("/{id}")
    public ResponseEntity<Subject> findSubjectById(@PathVariable Long id) {
        Subject subject = service.findSubjectById(id);
        return ResponseEntity.ok().body(subject);
    }

    // CREATE SUBJECT (object)
    @PostMapping("/create")
    public ResponseEntity<Subject> createSubject(@Valid @RequestBody Subject subjectDTO) {
        Subject newSubject = service.createSubject(subjectDTO);
        // ResponseEntity.created(...)  => HTTP status 201 Created
        // URI.create("/api/v1/subject/" + created.getId()) => E.g. /api/v1/subject/42
        //.body(created) JSON DTO object.
        return ResponseEntity.created(URI.create("/api/v1/subject/" + newSubject.getId())).body(newSubject);
    }

    // UPDATE SUBJECT (object)
    @PutMapping("/update")
    public ResponseEntity<Subject> updateSubject(@Valid @RequestBody Subject subjectDTO) {
        Subject updatedSubject = service.updateSubject(subjectDTO);
        return ResponseEntity.ok().body(updatedSubject);
    }

    // DELETE SUBJECT (id)
    @DeleteMapping("/delete/{{id}}")
    public ResponseEntity deleteSubject(@PathVariable Long id) {
        Subject deletedSubject = service.deleteSubject(id);
        return ResponseEntity.ok().body(deletedSubject.getName() + " is deleted");
    }
*/

}
