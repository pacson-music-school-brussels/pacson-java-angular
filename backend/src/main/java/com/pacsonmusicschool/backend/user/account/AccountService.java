package com.pacsonmusicschool.backend.user.account;

import com.pacsonmusicschool.backend.common.exception.BusinessRuleException;
import com.pacsonmusicschool.backend.common.exception.ConflictException;
import com.pacsonmusicschool.backend.user.account.DTOs.AccountBaseDTO;
import com.pacsonmusicschool.backend.user.account.DTOs.AccountRequestDTO;
import com.pacsonmusicschool.backend.common.exception.builder.ErrorCode;
import com.pacsonmusicschool.backend.common.exception.NotFoundException;
import com.pacsonmusicschool.backend.user.student.*;
import com.pacsonmusicschool.backend.user.teacher.DTOs.CreateTeacherRequestDTO;
import com.pacsonmusicschool.backend.user.teacher.TeacherService;
import org.aspectj.asm.internal.Relationship;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AccountService {

    private final AccountRepository repo;
    private final StudentService studentService;
    private final TeacherService teacherService;
    private final AccountMapper mapper;
    private final PasswordEncoder encoder;

    public AccountService(AccountRepository repo, AccountMapper mapper, StudentService studentService, TeacherService teacherService, PasswordEncoder encoder) {
        this.repo = repo;
        this.mapper = mapper;
        this.studentService = studentService;
        this.teacherService = teacherService;
        this.encoder = encoder;
    }

    // PARSE ROLE METHODS.
    // createAccount, setRole.
    private Role parseRoleOrDefault(String str) {
        if (str == null) {
            return Role.STUDENT;
        }
        // If str is not a value of Role throw exception.
        try {
            return Role.valueOf(str.toUpperCase());
        } catch (IllegalArgumentException _) {
            return Role.STUDENT;
        }
    }
    // END PARSE ROLE METHODS.

    // findAccountByRole.
    private Role parseRoleOrThrow(String str) {
        try {
            return Role.valueOf(str.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new BusinessRuleException(ErrorCode.INVALID_ROLE, "Role " + str + " does not exist.");
        }
    }


    // FIND ALL ACCOUNT (list of accounts) SIMPLE
    public List<AccountBaseDTO> findAllAccounts() {
        List<Account> accounts = repo.findAll();
        return accounts.stream().map(mapper::toResponseDTO).collect(Collectors.toList());
    }

    /*
    // FIND ALL ACCOUNT (list of accounts) WITH RELATIONAL DATABASE (usefull?)
    public List<AccountDeepDTO> findAllDeepAccounts(){
        List<Account> accounts = repo.findAll();
        return accounts.stream().map(mapper::toResponseDTO).collect(Collectors.toList());
    }*/

    // FIND BASE ACCOUNT BY ID (id)
    // TODO deep
    public AccountBaseDTO findAccountById(Long id) {
        Account account = repo.findById(id).orElseThrow(() -> new NotFoundException(ErrorCode.ACCOUNT_NOT_FOUND, "Account not found: " + id));
        return mapper.toResponseDTO(account);
    }

    // FIND ACCOUNT BY EMAIL
    public AccountBaseDTO findAccountByEmail(String email) {
        Account account = repo.findByEmail(email).orElseThrow(() -> new NotFoundException(ErrorCode.EMAIL_NOT_FOUND, "Account not found: " + email));
        return mapper.toResponseDTO(account);
    }

    // FIND ALL ACTIVE ACCOUNTS
    public List<AccountBaseDTO> findActiveAccounts() {
        List<Account> accounts = repo.findByActiveTrue();
        return accounts.stream().map(mapper::toResponseDTO).collect(Collectors.toList());
    }

    // FIND ALL INACTIVE ACCOUNTS
    public List<AccountBaseDTO> findInactiveAccounts() {
        List<Account> accounts = repo.findByActiveFalse();
        return accounts.stream().map(mapper::toResponseDTO).collect(Collectors.toList());
    }

    // FIND ACCOUNTS BY ROLE(Role)
    public List<AccountBaseDTO> findAccountsByRole(String str) {
        Role role = this.parseRoleOrThrow(str);
        List<Account> accounts = repo.findByRole(role);
        return accounts.stream().map(mapper::toResponseDTO).collect(Collectors.toList());
    }

    // PATCH SWITCH ACTIVE ACCOUNT
    public ResponseEntity switchAccountActive(Long id, Boolean active) {
        Account account = repo.findById(id).orElseThrow(() -> new NotFoundException(ErrorCode.ACCOUNT_NOT_FOUND, "Account not found: " + id));
        account.setActive(active);
        account.setAnonymizedAt(active ? null : Instant.now());
        repo.save(account);
        return ResponseEntity.ok(mapper.toResponseDTO(account));
    }

    // PATCH SET ROLE ACCOUNT.
    public AccountBaseDTO setRole(Long id, String str) {
        Account account = repo.findById(id).orElseThrow(() -> new NotFoundException(ErrorCode.ACCOUNT_NOT_FOUND, "Account not found: " + id));
        Role role = this.parseRoleOrDefault(str);
        account.setRole(role);
        account.setUpdatedAt(Instant.now());
        repo.save(account);
        return mapper.toResponseDTO(account);
    }

    // CREATE ACCOUNT (object)
    @Transactional
    public AccountBaseDTO createAccount(AccountRequestDTO accountDTO) {
        // Account.
        /*
          this.firstName = String;
        this.lastName = lastName;
        this.telephone = telephone;
        this.password: password not hashed,
        this.email = email;
        this.role = role;
        */
        Role role = this.parseRoleOrDefault(accountDTO.getRole());
        String pwd = encoder.encode(accountDTO.getPassword());
        Account account = new Account(
                accountDTO.getFirstName(),
                accountDTO.getLastName(),
                accountDTO.getTelephone(),
                accountDTO.getEmail(),
                role);
        account.setPassword(pwd);
        account.setActive(role == Role.TEACHER);
        // == Privacy == //
        // Boolean PrivacyPolicyAcceptedAt.
        if (accountDTO.getPrivacyPolicyAcceptedAt()) {
            account.setPrivacyPolicyAcceptedAt(Instant.now());
            // TODO Implement Privacy Policy Version logic.
            account.setPrivacyPolicyVersion("1");
        } else {
            throw new BusinessRuleException(ErrorCode.BAD_CREDENTIAL, "Privacy Policy must be accepted.");
        }

        try {
            // saveAndFlush forces an immediate INSERT to the DB and retrieves the generated id before calling createStudent.
            Account accountSaved = repo.saveAndFlush(account);
            // Create a student if type == STUDENT
            if (accountSaved.getRole() == Role.STUDENT) {
                studentService.createAdultFor(accountSaved);
                return mapper.toResponseDTO(accountSaved);
            }
            // Create a teacher if type == TEACHER
            if (accountSaved.getRole() == Role.TEACHER) {
                CreateTeacherRequestDTO teacher = new CreateTeacherRequestDTO(accountSaved.getId(), "No bio for the moment");
                teacherService.createTeacher(teacher);
                return mapper.toResponseDTO(accountSaved);
            }
            return mapper.toResponseDTO(accountSaved);
        } catch (DataIntegrityViolationException e) {
            throw new DataIntegrityViolationException(e.getMessage());
        }
    }

    // UPDATE ACCOUNT (object)
    /*{
          "firstName": "Julie",
          "lastName": "Dupont",
          "telephone": "0612345678",
          "profileUrl": "lqsnflesn",
          "email": "julie@test.com",
          "role": "STUDENT",
          "active": true,
          "anonymizedAt": null,
          "createdAt": "2026-12-21T12:09:55.560442Z",
          "emailVerifiedAt": null,
          "id": 1,
          "lastLoginAt": null,
          "privacyPolicyAcceptedAt": "2026-12-21T12:09:55.456832Z",
          "privacyPolicyVersion": "1",
          "updatedAt": "2026-12-21T15:19:51.576152Z"
    }*/
    public AccountBaseDTO updateAccount(AccountRequestDTO accountDTO) {
        Long _id = accountDTO.getId();
        if (_id == null) {
            return null;
        } else {
            Account account = repo.findById(_id).orElseThrow(() -> new NotFoundException(ErrorCode.ACCOUNT_NOT_FOUND, "Account not found: " + _id));
            account.setFirstName(accountDTO.getFirstName());
            account.setLastName(accountDTO.getLastName());
            account.setTelephone(accountDTO.getTelephone());
            account.setProfileUrl(accountDTO.getProfileUrl());
            account.setEmail(accountDTO.getEmail());
            account.setUpdatedAt(Instant.now());
            repo.save(account);
            return mapper.toResponseDTO(account);
        }
    }

}
