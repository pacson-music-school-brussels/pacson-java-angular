package com.pacsonmusicschool.backend.user.teacher;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.pacsonmusicschool.backend.common.exception.BusinessRuleException;
import com.pacsonmusicschool.backend.common.exception.ConflictException;
import com.pacsonmusicschool.backend.common.exception.NotFoundException;
import com.pacsonmusicschool.backend.common.exception.builder.ErrorCode;
import com.pacsonmusicschool.backend.user.account.Account;
import com.pacsonmusicschool.backend.user.account.AccountRepository;
import com.pacsonmusicschool.backend.user.account.Role;
import com.pacsonmusicschool.backend.user.teacher.DTOs.CreateTeacherRequestDTO;
import com.pacsonmusicschool.backend.user.teacher.DTOs.TeacherResponseDTO;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TeacherService {

    private final TeacherRepository teacherRepository;
    private final AccountRepository accountRepository;
    private final TeacherMapper teacherMapper;

    @Transactional
    public TeacherResponseDTO createTeacher(CreateTeacherRequestDTO request) {
        Account account = accountRepository.findById(request.accountId()).orElseThrow(() -> new NotFoundException(ErrorCode.ACCOUNT_NOT_FOUND , "Account not found"));
        requireTeacherRole(account);
        requireActiveAccount(account);   

        if (teacherRepository.existsByAccountId(account.getId())) {
            throw new ConflictException(ErrorCode.TEACHER_ALREADY_EXISTS, "This account already has a teacher profile");
        }

        Teacher teacher = new Teacher(account);
        teacher.setBio(request.bio());
        return teacherMapper.toDTO(teacherRepository.save(teacher));
    }

    @Transactional(readOnly = true)
    public TeacherResponseDTO findTeacherById(Long teacherId) {
        return teacherMapper.toDTO(findTeacher(teacherId));
    }

    @Transactional(readOnly = true)
    public List<TeacherResponseDTO> findAllTeachers() {
        return teacherRepository.findAll().stream().map(teacherMapper::toDTO).toList();
    }

    private Teacher findTeacher(Long teacherId) {
        return teacherRepository.findById(teacherId).orElseThrow(() -> new NotFoundException(ErrorCode.TEACHER_NOT_FOUND, "Teacher not found"));
    }

    private void requireTeacherRole(Account account) {
        if (account.getRole() != Role.TEACHER) {
            throw new BusinessRuleException(ErrorCode.ACCOUNT_NOT_TEACHER, "A teacher profile can only be linked to a teacher account");
        }
    }

    private void requireActiveAccount(Account account) {
        if (!Boolean.TRUE.equals(account.getActive())) {
            throw new BusinessRuleException(ErrorCode.ACCOUNT_INACTIVE, "A teacher profile cannot be linked to an inactive account");
        }
    }


    

}
