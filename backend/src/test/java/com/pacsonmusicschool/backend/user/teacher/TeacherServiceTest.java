package com.pacsonmusicschool.backend.user.teacher;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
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
import com.pacsonmusicschool.backend.user.teacher.DTOs.CreateTeacherRequestDTO;
import com.pacsonmusicschool.backend.user.teacher.DTOs.TeacherResponseDTO;
import com.pacsonmusicschool.backend.user.account.Role;


@ExtendWith(MockitoExtension.class)
class TeacherServiceTest {

    @Mock
    private TeacherRepository teacherRepository;

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private TeacherMapper teacherMapper;

    @InjectMocks
    private TeacherService teacherService;


    // createTeacher checks account exists (ACCOUNT_NOT_FOUND, 404),
    @Test
    void createTeacher_accountNotFound_throwNotFound() {

        when(accountRepository.findById(99L)).thenReturn(Optional.empty()); //When account doesn't exist

        CreateTeacherRequestDTO request = new CreateTeacherRequestDTO(99L, "Piano Teacher"); //Request to create teacher

        NotFoundException ex = assertThrows(NotFoundException.class, () -> teacherService.createTeacher(request)); //We expect method to return error NotFound

        assertEquals(ErrorCode.ACCOUNT_NOT_FOUND, ex.getErrorCode()); // We expect message to be the same as ErrorCode
    }

    private Account teacherAccount() {

        Account account = new Account("Marc", "Dupont", "+32470000000", "marc@pacson.be", Role.TEACHER);
        ReflectionTestUtils.setField(account, "id", 1L); // Special library that can change an id already created above
        return account; // Save the same account but with id=1.
    }


    //On success it saves a Teacher(account) with the bio from the request.
    @Test
    void createTeacher_validTeacherAccount_savesTeacherWithBio() {

        // The id=1 account from above
        Account account = teacherAccount(); 

        //When you search for account id=1 return the account that exists with this id
        when(accountRepository.findById(1L)).thenReturn(Optional.of(account)); 

        //When you check if teacher already exists for this account you return false
        when(teacherRepository.existsByAccountId(1L)).thenReturn(false); 

        teacherService.createTeacher(new CreateTeacherRequestDTO(1L, "Piano Teacher"));

        //This catches whatever Object goes to save (as there is no real save in tests)
        ArgumentCaptor<Teacher> captor = ArgumentCaptor.forClass(Teacher.class);

        //Asks the mock "were you called with save, exactly once?" If the service forgot to save, the test fails.
        verify(teacherRepository).save(captor.capture());

        assertEquals("Piano Teacher", captor.getValue().getBio());

        //checks that it is the very same Account object. That confirms the teacher is linked to Marc's account, not to some other one.
        assertSame(account, captor.getValue().getAccount());
    }

    // role is TEACHER (ACCOUNT_NOT_TEACHER, 422), 
    @Test
    void createTeacher_accountNotTeacher_throwsAccountNotTeacher() {

        Account account = new Account("Anna", "Peeters", "+32480000000", "anna@mail.be", Role.STUDENT);
        ReflectionTestUtils.setField(account, "id", 2L);

        when(accountRepository.findById(2L)).thenReturn(Optional.of(account)); 

        CreateTeacherRequestDTO request = new CreateTeacherRequestDTO(2L, "Bio"); //Request to create teacher

        BusinessRuleException ex = assertThrows(BusinessRuleException.class, () -> teacherService.createTeacher(request)); 

        assertEquals(ErrorCode.ACCOUNT_NOT_TEACHER, ex.getErrorCode()); 
    }

    // account is active (ACCOUNT_INACTIVE, 422)
    @Test
    void createTeacher_accountInactive_throwsAccountInactive() {

        Account account = teacherAccount();
        account.setActive(false);

        when(accountRepository.findById(1L)).thenReturn(Optional.of(account)); 

        CreateTeacherRequestDTO request = new CreateTeacherRequestDTO(1L, "Bio"); 

        BusinessRuleException ex = assertThrows(BusinessRuleException.class, () -> teacherService.createTeacher(request)); 

        assertEquals(ErrorCode.ACCOUNT_INACTIVE, ex.getErrorCode()); 
    }

    // then no profile yet (TEACHER_ALREADY_EXISTS, 409).
    @Test
    void createTeacher_teacherAlreadyExists_throwsTeacherAlreadyExists() {

        Account account = teacherAccount();

        when(accountRepository.findById(1L)).thenReturn(Optional.of(account)); 
        when(teacherRepository.existsByAccountId(1L)).thenReturn(true);

        CreateTeacherRequestDTO request = new CreateTeacherRequestDTO(1L, "Bio"); 

        ConflictException ex = assertThrows(ConflictException.class, () -> teacherService.createTeacher(request)); 

        assertEquals(ErrorCode.TEACHER_ALREADY_EXISTS, ex.getErrorCode()); 

        //Make sure nothing got saved (overkill but ok, good for refactoring errors)
        verify(teacherRepository, never()).save(any());
    }

    // findTeacherById happy path.
    @Test
    void findTeacherById_teacherExists_returnsMappedDTO() {
        TeacherResponseDTO dto = new TeacherResponseDTO(5L, 1L, "Marc", "Dupont", "marc@pacson.be", "Piano Teacher", null, true);
        Teacher teacher = new Teacher(teacherAccount());

        when(teacherRepository.findById(5L)).thenReturn(Optional.of(teacher));
        when(teacherMapper.toDTO(teacher)).thenReturn(dto);

        TeacherResponseDTO result = teacherService.findTeacherById(5L);

        //checks that service returned exactly the dto
        assertSame(dto, result);
    }

    // findTeacherById throws TEACHER_NOT_FOUND (404).
    @Test
    void findTeacherById_teacherNotFound_throwsTeacherNotFound() {

        when(teacherRepository.findById(5L)).thenReturn(Optional.empty()); 

        NotFoundException ex = assertThrows(NotFoundException.class, () -> teacherService.findTeacherById(5L)); //We expect method to return error NotFound

        assertEquals(ErrorCode.TEACHER_NOT_FOUND, ex.getErrorCode());

    }

    // findAllTeachers has no rule, only mapping.
    @Test
    void findAllTeachers_twoTeachers_returnsMappedList() {

        //So Java treats both teachers as diffent objects
        //mockup never mind the uniqueness
        Teacher teacher2 = new Teacher(teacherAccount());
        Teacher teacher1 = new Teacher(teacherAccount());
        //Ids changed by hand as there is no db connected to them
        TeacherResponseDTO dto1 = new TeacherResponseDTO(6L, 2L, "Maria", "Reyes", "maria@email.be", "Piano Teacher", null, true);
        TeacherResponseDTO dto2 = new TeacherResponseDTO(7L, 3L, "Dan", "Reyes", "maria@email.be", "Piano Teacher", null, true);

        when(teacherRepository.findAll()).thenReturn(List.of(teacher1, teacher2));

        //Not real mappers just do what we tell them when teacher1, then dto1.
        when(teacherMapper.toDTO(teacher1)).thenReturn(dto1);
        when(teacherMapper.toDTO(teacher2)).thenReturn(dto2);

        List<TeacherResponseDTO> result = teacherService.findAllTeachers();

        assertEquals(List.of(dto1, dto2), result);

    }






}
