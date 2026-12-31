package com.pacsonmusicschool.backend.user.student;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import com.pacsonmusicschool.backend.common.exception.BusinessRuleException;
import com.pacsonmusicschool.backend.common.exception.ConflictException;
import com.pacsonmusicschool.backend.common.exception.NotFoundException;
import com.pacsonmusicschool.backend.common.exception.builder.ErrorCode;
import com.pacsonmusicschool.backend.user.account.Account;
import com.pacsonmusicschool.backend.user.account.AccountRepository;
import com.pacsonmusicschool.backend.user.account.Role;

@ExtendWith(MockitoExtension.class)
public class StudentServiceTest {

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private StudentMapper studentMapper;

    @InjectMocks
    private StudentService studentService;

    private Account studentAccount() {
        Account account = new Account("Anna", "Peeters", "+32480000000", "anna@email.be", Role.STUDENT);
        ReflectionTestUtils.setField(account, "id", 1L);
        return account;
    }

    //findStudentsByAccountId found map
    @Test
    void findStudentsByAccountId_accountHasTwoStudents_returnsMappedList() {

        Student student1 = new Student();
        student1.setFirstName("Anna");
        student1.setLastName("Peeters");
        student1.setStudentType(StudentType.ADULT);
        Student student2 = new Student();
        student2.setFirstName("Lucas");
        student2.setLastName("Peeters");
        student2.setStudentType(StudentType.CHILD);
        //Ids changed by hand as there is no db connected to them
        StudentResponseDTO dto1 = new StudentResponseDTO(1L, "Anna", "Peeters", StudentType.ADULT, true);
        StudentResponseDTO dto2 = new StudentResponseDTO(2L, "Lucas", "Peeters", StudentType.CHILD, true);
        //Not real mappers just do what we tell them when studnt1, then dto1.
        when(studentRepository.findByAccountId(1L)).thenReturn(List.of(student1, student2));
        when(studentMapper.toDTO(student1)).thenReturn(dto1);
        when(studentMapper.toDTO(student2)).thenReturn(dto2);

        List<StudentResponseDTO> result = studentService.findStudentsByAccountId(1L);

        assertEquals(List.of(dto1, dto2), result);

    }
    
    //findStudentByAccountId returns empty list
    @Test
    void findStudentsByAccountId_accountHasNoStudents_returnsEmptyList() {
        when(studentRepository.findByAccountId(1L)).thenReturn(List.of());

        List<StudentResponseDTO> result = studentService.findStudentsByAccountId(1L);

        assertTrue(result.isEmpty());

    }

        
    //findStudentById found
    @Test
    void findStudentById_studentExists_returnMappedDTO() {
        StudentResponseDTO dto = new StudentResponseDTO(5L, "Anna", "Peeters", StudentType.ADULT, true);
        Student student = new Student();
        student.setFirstName("Anna");
        student.setLastName("Peeters");
        student.setStudentType(StudentType.ADULT);    
        student.setId(5L);

        when(studentRepository.findByAccountIdAndId(1L, 5L)).thenReturn(Optional.of(student));
        when(studentMapper.toDTO(student)).thenReturn(dto);

        StudentResponseDTO result = studentService.findStudentById(1L, 5L);

        //checks that service returned exactly the dto
        assertSame(dto, result);
    }

    //findStudentById STUDENT_NOT_FOUND
    @Test
    void findStudentById_studentNotFound_throwsStudentNotFound() {

        when(studentRepository.findByAccountIdAndId(1L, 5L)).thenReturn(Optional.empty());

        NotFoundException ex = assertThrows(NotFoundException.class, () -> studentService.findStudentById(1L, 5L)); 

        assertEquals(ErrorCode.STUDENT_NOT_FOUND, ex.getErrorCode());

    }

    //createChildStudent	valid (type CHILD, names, account set); 
    @Test
    void createChildStudent_validStudentAccount_savesChildStudentWithSameAccountId() {
        
        Account account = studentAccount(); 

        when(accountRepository.findById(1L)).thenReturn(Optional.of(account)); 
        //This makes the fake repository return the same student it was given.
        when(studentRepository.save(any(Student.class))).thenAnswer(inv -> inv.getArgument(0));

        StudentResponseDTO dto = new StudentResponseDTO(5L, "Lucas", "Jansens", StudentType.CHILD, true);
        when(studentMapper.toDTO(any(Student.class))).thenReturn(dto);

        CreateChildRequestDTO request = new CreateChildRequestDTO("Lucas", "Jansens");
        StudentResponseDTO result = studentService.createChildStudent(1L, request);

        // Catches the Student the service built and passed to save, and checks save was called once.
        ArgumentCaptor<Student> captor = ArgumentCaptor.forClass(Student.class);

        //Asks the mock "were you called with save, exactly once?" If the service forgot to save, the test fails.
        verify(studentRepository).save(captor.capture());
        Student saved = captor.getValue();

        assertSame(dto, result);
        assertEquals(StudentType.CHILD, saved.getStudentType());
        assertEquals("Lucas", saved.getFirstName());
        assertEquals("Jansens", saved.getLastName());
        // Same Account object: the child is linked to Anna's account, not to another one.
        assertSame(account, saved.getAccount());
    }

    // ..ACCOUNT_NOT_FOUND; 
    @Test
    void createChildStudent_accountNotFound_throwsAccountNotFound() {

        when(accountRepository.findById(99L)).thenReturn(Optional.empty());

        CreateChildRequestDTO request = new CreateChildRequestDTO("Lucas", "Peeters");

        NotFoundException ex = assertThrows(NotFoundException.class, () -> studentService.createChildStudent(99L, request));

        assertEquals(ErrorCode.ACCOUNT_NOT_FOUND, ex.getErrorCode());

        verify(studentRepository, never()).save(any()); //Make sure nothing is saved


    }

    // ..ACCOUNT_NOT_STUDENT; 
    @Test
    void createChildStudent_accountNotStudent_throwsAccountNotStudent() {

        Account account = new Account("Marc", "Jansens", "+32480000001", "mark@email.be", Role.TEACHER);
        ReflectionTestUtils.setField(account, "id", 1L);

        when(accountRepository.findById(1L)).thenReturn(Optional.of(account));

        CreateChildRequestDTO request = new CreateChildRequestDTO("Lucas", "Peeters");

        BusinessRuleException ex = assertThrows(BusinessRuleException.class, () -> studentService.createChildStudent(1L, request));

        assertEquals(ErrorCode.ACCOUNT_NOT_STUDENT, ex.getErrorCode());

        verify(studentRepository, never()).save(any()); //Make sure nothing is saved

    }

    // ..ACCOUNT_INACTIVE
    @Test
    void createChildStudent_accountInactive_throwsAccountInactive() {
        Account account = studentAccount();
        account.setActive(false);

        when(accountRepository.findById(1L)).thenReturn(Optional.of(account)); 

        CreateChildRequestDTO request = new CreateChildRequestDTO("Lucas", "Peeters"); 

        BusinessRuleException ex = assertThrows(BusinessRuleException.class, () -> studentService.createChildStudent(1L, request)); 

        assertEquals(ErrorCode.ACCOUNT_INACTIVE, ex.getErrorCode()); 

        verify(studentRepository, never()).save(any()); //Make sure nothing is saved

    }

    //createAdultFor	valid (type ADULT, names copied from the account); 
    @Test
    void createAdultFor_validStudentAccount_savesAdultWithAccountNames() {
        Account account = studentAccount();

        when(studentRepository.existsByAccountIdAndStudentType(1L, StudentType.ADULT)).thenReturn(false);

        studentService.createAdultFor(account);

        ArgumentCaptor<Student> captor = ArgumentCaptor.forClass(Student.class);

        verify(studentRepository).save(captor.capture());

        Student saved = captor.getValue();

        assertEquals(StudentType.ADULT, saved.getStudentType());
        assertEquals("Anna", saved.getFirstName());
        assertEquals("Peeters", saved.getLastName());
        assertSame(account, saved.getAccount());

    }

    // ..ACCOUNT_NOT_STUDENT
    @Test
    void createAdultFor_accountNotStudent_throwsAccountNotStudent() {

        Account account = new Account("Elena", "White", "+32480000002", "elena@email.be", Role.ADMIN);
        account.setId(1L);

        BusinessRuleException ex = assertThrows(BusinessRuleException.class, () -> studentService.createAdultFor(account));

        assertEquals(ErrorCode.ACCOUNT_NOT_STUDENT, ex.getErrorCode()); 

        verify(studentRepository, never()).save(any()); //Make sure nothing is saved

    }

    // ..STUDENT_ALREADY_EXISTS
    @Test
    void createAdultFor_adultAlreadyExists_throwsStudentAlreadyExists() {

        Account account = studentAccount();

        when(studentRepository.existsByAccountIdAndStudentType(1L, StudentType.ADULT)).thenReturn(true);

        ConflictException ex = assertThrows(ConflictException.class, () -> studentService.createAdultFor(account));

        assertEquals(ErrorCode.STUDENT_ALREADY_EXISTS, ex.getErrorCode()); 

        verify(studentRepository, never()).save(any()); //Make sure nothing is saved

    }

    //updateStudent	child, both names; 
    @Test
    void updateStudent_childBothNames_updatesBothNames() {

        Student childStudent = new Student();
        childStudent.setId(5L);
        childStudent.setFirstName("Lucas");
        childStudent.setLastName("Peeters");
        childStudent.setStudentType(StudentType.CHILD);

        when((studentRepository.findByAccountIdAndId(1L, 5L))).thenReturn(Optional.of(childStudent));
        StudentResponseDTO dto = new StudentResponseDTO(5L, "Lucas", "Peeters", StudentType.CHILD, true);
        when(studentMapper.toDTO(childStudent)).thenReturn(dto);

        StudentUpdateRequestDTO request = new StudentUpdateRequestDTO("Maria", "Jansens");

        StudentResponseDTO result = studentService.updateStudent(1L, 5L, request);

        assertSame(dto, result);
        assertEquals("Maria", childStudent.getFirstName());
        assertEquals("Jansens", childStudent.getLastName());

    }

    // ..child, only one name (null means unchanged); 
    @Test
    void updateStudent_childOneName_updateOnlyOneName() {
        Student childStudent = new Student();
        childStudent.setId(5L);
        childStudent.setFirstName("Lucas");
        childStudent.setLastName("Peeters");
        childStudent.setStudentType(StudentType.CHILD);

        when((studentRepository.findByAccountIdAndId(1L, 5L))).thenReturn(Optional.of(childStudent));
        StudentResponseDTO dto = new StudentResponseDTO(5L, "Lucas", "Peeters", StudentType.CHILD, true);
        when(studentMapper.toDTO(childStudent)).thenReturn(dto);

        StudentUpdateRequestDTO request = new StudentUpdateRequestDTO(null, "Jansens");

        StudentResponseDTO result = studentService.updateStudent(1L, 5L, request);

        assertSame(dto, result);
        assertEquals("Lucas", childStudent.getFirstName());
        assertEquals("Jansens", childStudent.getLastName());

    }

    // ..adult gives STUDENT_ADULT_NAME_FROM_ACCOUNT; 
    @Test
    void updateStudent_adultStudent_throwsAdultNameFromAccount() {

        Student student = new Student();
        student.setId(5L);
        student.setFirstName("Anna");
        student.setLastName("Peeters");
        student.setStudentType(StudentType.ADULT);

        when((studentRepository.findByAccountIdAndId(1L, 5L))).thenReturn(Optional.of(student));

        StudentUpdateRequestDTO request = new StudentUpdateRequestDTO("Anna", "Jansens");


        BusinessRuleException ex = assertThrows(BusinessRuleException.class, () -> studentService.updateStudent(1L, 5L, request));

        assertEquals(ErrorCode.STUDENT_ADULT_NAME_FROM_ACCOUNT, ex.getErrorCode());

        assertEquals("Peeters", student.getLastName());

    }

    // ..STUDENT_NOT_FOUND
    @Test
    void updateStudent_studentNotFound_throwsStudentNotFound() {

        when(studentRepository.findByAccountIdAndId(1L, 5L)).thenReturn(Optional.empty());
        StudentUpdateRequestDTO request = new StudentUpdateRequestDTO("Anna", "Jansens");


        NotFoundException ex = assertThrows(NotFoundException.class, () -> studentService.updateStudent(1L, 5L, request));

        assertEquals(ErrorCode.STUDENT_NOT_FOUND, ex.getErrorCode());

    }

    //syncAdultNames	adult exists and gets the new names; 
    @Test
    void syncAdultNames_adultExists_copiesNewNames() {

        Account account = studentAccount();
        account.setFirstName("Annie");
        account.setLastName("Dupont");

        Student student = new Student();
        student.setFirstName("Anna");
        student.setLastName("Peeters");
        student.setStudentType(StudentType.ADULT);;

        when(studentRepository.findByAccountIdAndStudentType(1L, StudentType.ADULT)).thenReturn(Optional.of(student));

        studentService.syncAdultNames(account);

        assertEquals("Annie", student.getFirstName());
        assertEquals("Dupont", student.getLastName());

    }

    // ..no adult, nothing happens
    @Test
    void syncAdultNames_noAdult_doesNothing() {

        Account account = studentAccount();
        account.setFirstName("Annie");
        account.setLastName("Dupont");

        Student student = new Student();
        student.setFirstName("Anna");
        student.setLastName("Peeters");
        student.setStudentType(StudentType.CHILD);

        when(studentRepository.findByAccountIdAndStudentType(1L, StudentType.ADULT)).thenReturn(Optional.empty());

        studentService.syncAdultNames(account);

        assertEquals("Anna", student.getFirstName());
        assertEquals("Peeters", student.getLastName());

        verify(studentRepository, never()).save(any());

    }

    //deactivateStudent	sets inactive; 
    @Test
    void deactivateStudent_studentExists_setsInactive() {

        Student student = new Student();
        student.setActive(true);
        student.setFirstName("Lucas");
        student.setLastName("Peeters");
        student.setId(5L);

        when(studentRepository.findByAccountIdAndId(1L, 5L)).thenReturn(Optional.of(student));

        studentService.deactivateStudent(1L, 5L);

        assertFalse(student.isActive());

    }

    // ..STUDENT_NOT_FOUND
    @Test
    void deactivateStudent_studentNotFound_throwsStudentNotFound() {

        when(studentRepository.findByAccountIdAndId(1L, 5L)).thenReturn(Optional.empty());

        NotFoundException ex = assertThrows(NotFoundException.class, () -> studentService.deactivateStudent(1L, 5L));

        assertEquals(ErrorCode.STUDENT_NOT_FOUND, ex.getErrorCode());
    }

    //Safe to call twice (an inactive student stays inactive if you deactivate him)
    @Test
    void deactivateStudent_alreadyInactive_staysInactive() {

        Student student = new Student();
        student.setActive(false);
        student.setFirstName("Lucas");
        student.setLastName("Peeters");
        student.setId(5L);

        when(studentRepository.findByAccountIdAndId(1L, 5L)).thenReturn(Optional.of(student));

        assertDoesNotThrow(() -> studentService.deactivateStudent(1L, 5L));

        assertFalse(student.isActive());
    }

    //reactivateStudent	sets active; 
    @Test
    void reactivateStudent_accountActive_setsStudentActive() {

        Account account = studentAccount();
        Student childStudent = new Student();
        childStudent.setActive(false);
        childStudent.setFirstName("Lucas");
        childStudent.setLastName("Peeters");
        childStudent.setId(5L);
        childStudent.setAccount(account);

        when(studentRepository.findByAccountIdAndId(1L, 5L)).thenReturn(Optional.of(childStudent));
        StudentResponseDTO dto = new StudentResponseDTO(5L, "Lucas", "Peeters", StudentType.CHILD, false);
        when(studentMapper.toDTO(childStudent)).thenReturn(dto);

        StudentResponseDTO result = studentService.reactivateStudent(1L, 5L);

        assertSame(dto, result);
        assertTrue(childStudent.isActive());

    }
    
    // ..ACCOUNT_INACTIVE
    @Test
    void reactivateStudent_accountInactive_throwsAccountInactive() {

        Account account = studentAccount();
        account.setActive(false);

        Student childStudent = new Student();
        childStudent.setActive(false);
        childStudent.setFirstName("Lucas");
        childStudent.setLastName("Peeters");
        childStudent.setId(5L);
        childStudent.setAccount(account);

        when(studentRepository.findByAccountIdAndId(1L, 5L)).thenReturn(Optional.of(childStudent));
        
        BusinessRuleException ex = assertThrows(BusinessRuleException.class, () -> studentService.reactivateStudent(1L, 5L));

        assertEquals(ErrorCode.ACCOUNT_INACTIVE, ex.getErrorCode());

        assertFalse(childStudent.isActive());

    }

    //student not found
    @Test
    void reactivateStudent_studentNotFound_throwsStudentNotFound() {

        when(studentRepository.findByAccountIdAndId(1L, 5L)).thenReturn(Optional.empty());

        NotFoundException ex = assertThrows(NotFoundException.class, () -> studentService.reactivateStudent(1L, 5L));

        assertEquals(ErrorCode.STUDENT_NOT_FOUND, ex.getErrorCode());
        
    }

}
