package com.pacsonmusicschool.backend.user.student;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.pacsonmusicschool.backend.common.exception.BusinessRuleException;
import com.pacsonmusicschool.backend.common.exception.ConflictException;
import com.pacsonmusicschool.backend.common.exception.builder.ErrorCode;
import com.pacsonmusicschool.backend.common.exception.NotFoundException;
import com.pacsonmusicschool.backend.user.account.AccountRepository;
import com.pacsonmusicschool.backend.user.account.Role;
import com.pacsonmusicschool.backend.user.account.Account;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class StudentService {

    private final StudentRepository studentRepository;
    private final AccountRepository accountRepository;
    private final StudentMapper studentMapper;

    @Transactional(readOnly = true)
    public List<StudentResponseDTO> findStudentsByAccountId(Long accountId) {
        return studentRepository.findByAccountId(accountId).stream()
                .map(studentMapper::toDTO)
                .toList();
    }
    
    @Transactional(readOnly = true)
    public StudentResponseDTO findStudentById(Long accountId, Long studentId) {
        Student student = findOwnedStudent(accountId, studentId);
        return studentMapper.toDTO(student);
    }

    // The account must exist, be a STUDENT account and be active.
    @Transactional
    public StudentResponseDTO createChildStudent(Long accountId, CreateChildRequestDTO request) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new NotFoundException(ErrorCode.ACCOUNT_NOT_FOUND, "Account not found"));
        requireStudentRole(account);
        requireActiveAccount(account);

        Student student = new Student();
        student.setAccount(account);
        student.setFirstName(request.firstName());
        student.setLastName(request.lastName());
        student.setStudentType(StudentType.CHILD);
        return studentMapper.toDTO(studentRepository.save(student));
    }


    // Called by AccountService after the account is saved, in the same transaction.
    // No active check: a new account can be inactive until its email is verified.
    @Transactional
    public void createAdultFor(Account account) {
        requireStudentRole(account);

        if (studentRepository.existsByAccountIdAndStudentType(account.getId(), StudentType.ADULT)) {
            throw new ConflictException(ErrorCode.STUDENT_ALREADY_EXISTS,
                    "An adult student already exists in this account");
        }

        Student student = new Student();
        student.setAccount(account);
        student.setFirstName(account.getFirstName());
        student.setLastName(account.getLastName());
        student.setStudentType(StudentType.ADULT);
        studentRepository.save(student);
    }


    // Only a CHILD is changed here. An ADULT's names come from the account (see syncAdultNames).
    @Transactional
    public StudentResponseDTO updateStudent(Long accountId, Long studentId, StudentUpdateRequestDTO request) {
        Student student = findOwnedStudent(accountId, studentId);
        if (student.getStudentType() == StudentType.ADULT) {
            throw new BusinessRuleException(ErrorCode.STUDENT_ADULT_NAME_FROM_ACCOUNT,
                    "An adult student's name comes from the account. Update the account instead.");
        }

        if (request.firstName() != null) {
            student.setFirstName(request.firstName());
        }
        if (request.lastName() != null) {
            student.setLastName(request.lastName());
        }
        return studentMapper.toDTO(student);
    }

    // Called by AccountService in the same transaction when account names change.
    @Transactional
    public void syncAdultNames(Account account) {
        studentRepository.findByAccountIdAndStudentType(account.getId(), StudentType.ADULT)
                .ifPresent(student -> {
                    student.setFirstName(account.getFirstName());
                    student.setLastName(account.getLastName());
                });
    }

    /**
     * Soft delete: flips the active flag, the row stays because enrolments and payments refer to it.
     * Not called by controllers. EnrolmentService cancels enrolments and refunds first,
     * then calls this in the same transaction. Safe to call twice.
     */
    @Transactional
    public void deactivateStudent(Long accountId, Long studentId) {
        findOwnedStudent(accountId, studentId).setActive(false);
    }

    @Transactional
    public StudentResponseDTO reactivateStudent(Long accountId, Long studentId) {
        Student student = findOwnedStudent(accountId, studentId);
        requireActiveAccount(student.getAccount());
        student.setActive(true);
        return studentMapper.toDTO(student);
    }


    private Student findOwnedStudent(Long accountId, Long studentId) {
        return studentRepository.findByIdAndAccountId(studentId, accountId)
        .orElseThrow(() -> new NotFoundException(ErrorCode.STUDENT_NOT_FOUND, "Student not found or does not belong to this account"));
    }

    private void requireStudentRole(Account account) {
        if (account.getRole() != Role.STUDENT) {
            throw new BusinessRuleException(ErrorCode.ACCOUNT_NOT_STUDENT,
                    "Students can only be added to a student account");
        }
    }

    private void requireActiveAccount(Account account) {
        if (!Boolean.TRUE.equals(account.getActive())) {
            throw new BusinessRuleException(ErrorCode.ACCOUNT_INACTIVE,
                    "Students cannot be added to an inactive account");
        }
    }

}

