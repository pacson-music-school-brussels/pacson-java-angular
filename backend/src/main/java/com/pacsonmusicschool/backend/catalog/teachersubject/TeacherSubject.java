package com.pacsonmusicschool.backend.catalog.teachersubject;

import com.pacsonmusicschool.backend.catalog.subject.Subject;
import com.pacsonmusicschool.backend.user.teacher.Teacher;
import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GenerationType;
import lombok.Getter;
import lombok.NoArgsConstructor;
import jakarta.persistence.*;
import lombok.Setter;

@Entity
@Table(
        name = "teacher_subject",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_teacher_subject",
                columnNames = {"subject_id", "teacher_id"}
        ))
@Getter
@Setter
@NoArgsConstructor
public class TeacherSubject {
    // PRIMARY KEY
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    // FK TEACHER ID
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "teacher_id", nullable = false)
    private Teacher teacher;

    // FK SUBJECT ID
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "subject_id", nullable = false)
    private Subject subject;

    // ROLE (varchar(10), NOT NULL, PRIMARY/BACKUP)
    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false, length = 50)
    private TeacherRole role = TeacherRole.PRIMARY;

    // VIDEO URL (varchar(500), nullable)
    @Column(name = "video_url")
    private String videoUrl;

    public TeacherSubject(Teacher teacher, Subject subject) {
        this.teacher = teacher;
        this.subject = subject;
    }

    public Long D() {
        return null;
    }
}
/*
teacher_subject
PK id (int, NOT NULL)
FK teacher_id (int, NOT NULL)
FK subject_id (int, NOT NULL)
role (varchar(10), NOT NULL, PRIMARY/BACKUP)
video_url (varchar(500), nullable)

RULES
Unique (teacher_id, subject_id): one role per teacher per subject.
CHECK role in (PRIMARY, BACKUP).
Partial unique (subject_id) WHERE role = 'PRIMARY': at most one primary per subject.
CHECK role <> 'PRIMARY' OR video_url IS NOT NULL: a primary always has a video. A backup's video is optional but recommended, so promotion is instant.
Example: Piano has Eva (PRIMARY, video) and Louis (BACKUP). Louis is also PRIMARY of Drums.
Service rules: see docs/business-rules.md, section "Primary teacher changes".
Index: (subject_id). (teacher_id) is covered by the unique.
*/
