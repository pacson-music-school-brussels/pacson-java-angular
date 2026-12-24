package com.pacsonmusicschool.backend.user.student;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface StudentRepository extends JpaRepository<Student, Long> {

    Optional<Student> findByIdAndAccountId(Long id, Long accountId); //return 404 if student not found or does not belong to account

    List<Student> findByAccountId(Long accountId);

    boolean existsByAccountIdAndStudentType(Long accountId, StudentType studentType);

    Optional<Student> findByAccountIdAndStudentType(Long accountId, StudentType studentType);

}
