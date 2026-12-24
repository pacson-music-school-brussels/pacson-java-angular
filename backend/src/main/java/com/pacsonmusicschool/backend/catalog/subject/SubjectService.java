package com.pacsonmusicschool.backend.catalog.subject;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

@Service
public class SubjectService {
    private final SubjectRepository repo;

    public SubjectService(SubjectRepository repo) {
        this.repo = repo;
    }
    // GET ALL
  /*  public List<Subject>  findAllSubjects() {
         repo.findAll();
        return

    }*/
    // GET BY ID
   /* public Subject  findSubjectById(Long id) {
        return

    }*/
    // CREATE
    /*public List<Subject>  createSubject(Subject subject) {
        return

    }*/
    // UPDATE
   /* public ResponseEntity<Subject> updateSubject() {
        return

    }*/
    // DELETE
    /*public ResponseEntity  deleteSubject(Long id) {
        // TODO check subject is not in an enrollment.
        // TODO replace with another subject.
        return

    }*/

}




