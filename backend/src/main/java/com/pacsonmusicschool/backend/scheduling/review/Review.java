package com.pacsonmusicschool.backend.scheduling.review;

import com.pacsonmusicschool.backend.enrollment.Enrollment;
import com.pacsonmusicschool.backend.user.teacher.Teacher;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

@Entity
@Table(name = "review")
@Getter
@Setter
@NoArgsConstructor
public class Review {

    // PRIMARY KEY
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="id")
    private Long id;
    // FK ENROLLMENT
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="enrollment_id" ,nullable = false, unique = true)
    private Enrollment enrollment;

    // FK TEACHER
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "teacher_id", nullable = false)
    private Teacher teacher;

    // TEXT
    @Column(name="body", nullable=false, columnDefinition = "TEXT")
    private String body;

    // CREATED AT
    @CreationTimestamp
    @Column(name="created_at", nullable = false)
    private Instant createdAt = Instant.now();

    public Review(Teacher teacher, Enrollment enrollment, String body){
        this.teacher = teacher;
        this.enrollment = enrollment;
        this.body = body;
    }
}

/*
    consultation_review
    PK id (int, NOT NULL)
    FK Enrollment (Long, NOT NULL, unique)
    FK teacher_id (Long, NOT NULL, the author)
    review_text (text, NOT NULL)
    created_at (TIMESTAMPTZ, NOT NULL)
    RULES

    One review per consultation (unique session_student_id).
    Service: the session is FIRST_CONSULTATION and COMPLETED, and teacher_id = session.teacher_id.
    A review is never edited. A correction is an admin override with an audit_log row.
    Unlock = a review exists for this student and subject (through session_student, then session.subject_id).
    Deleted on erasure. The session_student row stays and is anonymised through the student.
    Index (teacher_id).
 */
