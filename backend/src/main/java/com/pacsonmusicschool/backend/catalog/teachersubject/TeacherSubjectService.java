package com.pacsonmusicschool.backend.catalog.teachersubject;

import com.pacsonmusicschool.backend.catalog.subject.Subject;
import com.pacsonmusicschool.backend.catalog.subject.SubjectRepository;
import com.pacsonmusicschool.backend.catalog.teachersubject.DTOs.TeacherSubjectRequestDTO;
import com.pacsonmusicschool.backend.catalog.teachersubject.DTOs.TeacherSubjectResponseDTO;
import com.pacsonmusicschool.backend.catalog.teachersubject.DTOs.TeacherSubjectUpdateDTO;
import com.pacsonmusicschool.backend.common.exception.BusinessRuleException;
import com.pacsonmusicschool.backend.common.exception.NotFoundException;
import com.pacsonmusicschool.backend.common.exception.builder.ErrorCode;
import com.pacsonmusicschool.backend.user.teacher.Teacher;
import com.pacsonmusicschool.backend.user.teacher.TeacherRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class TeacherSubjectService {

    private final TeacherSubjectRepository repo;
    private final TeacherSubjectMapper mapper;
    private final SubjectRepository subjectRepo;
    private final TeacherRepository teacherRepo;

    public TeacherSubjectService(TeacherSubjectRepository repo, TeacherSubjectMapper mapper, SubjectRepository subjectRepo, TeacherRepository teacherService) {
        this.repo = repo;
        this.mapper = mapper;
        this.subjectRepo = subjectRepo;
        this.teacherRepo = teacherService;
    }

    // FIND ALL TEACHER-SUBJECT.
    public List<TeacherSubjectResponseDTO> findAllSubjectTeacher() {
        List<TeacherSubject> tsList = repo.findAll();
        return tsList.stream().map(mapper::toResponseDTO).collect(Collectors.toList());
    }

    // FIND BY SUBJECT ID AND/OR TEACHER ID.
    public List<TeacherSubjectResponseDTO> findSubjectTeacherBySubjectOrTeacher(Long subjectId, Long teacherId) {
        List<TeacherSubject> tsList;
        if (subjectId == null && teacherId == null) {
            return List.of();
        } else if (subjectId == null) {
            tsList = repo.findByTeacherId(teacherId);
            return tsList.stream().map(mapper::toResponseDTO).collect(Collectors.toList());
        } else if (teacherId == null) {
            tsList = repo.findBySubjectId(subjectId);
            return tsList.stream().map(mapper::toResponseDTO).collect(Collectors.toList());
        } else {
            tsList = repo.findBySubjectId(subjectId);
            return tsList.stream().filter(item -> item.getTeacher().getId().equals(teacherId)).map(mapper::toResponseDTO).collect(Collectors.toList());
        }
    }

    // CREATE
    public TeacherSubjectResponseDTO createSubjectTeacher(TeacherSubjectRequestDTO tsDTO) {

        Teacher teacher = teacherRepo.findById(tsDTO.getTeacherId()).orElseThrow(() -> new NotFoundException(ErrorCode.ENTITY_NOT_FOUND, "Teacher not found: " + tsDTO.getTeacherId()));
        Subject subject = subjectRepo.findById(tsDTO.getSubjectId()).orElseThrow(() -> new NotFoundException(ErrorCode.ENTITY_NOT_FOUND, "Subject not found: " + tsDTO.getSubjectId()));

        TeacherSubject ts = new TeacherSubject(teacher, subject);
        TeacherRole role = tsDTO.getTeacherRole();
        if (role != null) {
            ts.setRole(role);
        }
        ts.setVideoUrl(tsDTO.getVideoUrl());
        repo.save(ts);
        return mapper.toResponseDTO(ts);
    }

    // UPDATE
    public TeacherSubjectResponseDTO updateSubjectTeacher(TeacherSubjectUpdateDTO tsDTO) {
        TeacherSubject ts = repo.findById(tsDTO.getId()).orElseThrow(() -> new NotFoundException(ErrorCode.ENTITY_NOT_FOUND, "TeacherSubject not found: " + tsDTO.getId()));
        // Teacher
        Long tId = tsDTO.getTeacherId();
        if (tId != null && !tId.equals(ts.getTeacher().getId())) {
            Teacher teacher = teacherRepo.findById(tId).orElseThrow(() -> new NotFoundException(ErrorCode.ENTITY_NOT_FOUND, "Teacher not found: " + tId));
            ts.setTeacher(teacher);
        }
        // Subject
        Long sId = tsDTO.getSubjectId();
        if (sId != null && !sId.equals(ts.getSubject().getId())) {
            Subject subject = subjectRepo.findById(sId).orElseThrow(() -> new NotFoundException(ErrorCode.ENTITY_NOT_FOUND, "Subject not found: " + sId));
            ts.setSubject(subject);
        }
        // Role
        if (tsDTO.getTeacherRole() != null) {
            ts.setRole(tsDTO.getTeacherRole());
        }
        // Video
        if (tsDTO.getVideoUrl() != null) {
            ts.setVideoUrl(tsDTO.getVideoUrl());
        }

        repo.save(ts);
        return mapper.toResponseDTO(ts);
    }

    // SET VIDEO URL
    public TeacherSubjectResponseDTO setTeacherSubjectVideo(Long id, String video_url) {
        TeacherSubject ts = repo.findById(id).orElseThrow(() -> new NotFoundException(ErrorCode.ENTITY_NOT_FOUND, "TeacherSubject not found: " + id));

        ts.setVideoUrl(video_url);
        repo.save(ts);

        return mapper.toResponseDTO(ts);
    }

    // DELETE
    public void deleteTeacherSubject(Long tsId) {
        TeacherSubject ts = repo.findById(tsId).orElseThrow(() -> new NotFoundException(ErrorCode.ENTITY_NOT_FOUND, "TeacherSubject " + tsId + " not found"));
        if (ts.getRole() == TeacherRole.PRIMARY) {
            throw new BusinessRuleException(ErrorCode.PRIMARY_TEACHER_COULD_NOT_BE_DELETED, "Please switch teacher instead");
        }
        repo.delete(ts);
    }

}
