package com.pacsonmusicschool.backend.catalog.teachersubject;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TeacherSubjectRepository extends JpaRepository<TeacherSubject, Long> {
    List<TeacherSubject> findBySubjectId(Long id);
    List<TeacherSubject> findByTeacherId(Long id);
}
