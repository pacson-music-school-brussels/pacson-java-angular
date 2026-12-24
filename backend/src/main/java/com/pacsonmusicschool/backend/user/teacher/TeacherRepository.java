package com.pacsonmusicschool.backend.user.teacher;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;



public interface TeacherRepository  extends JpaRepository<Teacher, Long> {

    Optional<Teacher> findByIdAndAccountId(Long id, Long accountId); //return 404 if teacher not found

    boolean existsByAccountId(Long accountId);

    
} 

