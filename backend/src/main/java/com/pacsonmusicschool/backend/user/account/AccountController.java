package com.pacsonmusicschool.backend.user.account;


import com.pacsonmusicschool.backend.user.account.DTOs.AccountBaseDTO;
import com.pacsonmusicschool.backend.user.account.DTOs.AccountRequestDTO;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/account")
public class AccountController {

    private final AccountService service;

    // Constructor.
    public AccountController(AccountService service) {
        this.service = service;
    }


    // GET ALL ACCOUNT (list of accounts) SIMPLE
    @GetMapping
    public ResponseEntity<List<AccountBaseDTO>> findAllAccounts() {
        List<AccountBaseDTO> accounts = service.findAllAccounts();
        return ResponseEntity.ok().body(accounts);
    }

    // GET ALL ACCOUNT (list of accounts) WITH RELATIONAL DATABSE (usefull?)


    // GET BASE ACCOUNT BY ID (id)
    @GetMapping("/{id}")
    public ResponseEntity<AccountBaseDTO> findAccountById(@PathVariable Long id) {
        AccountBaseDTO account = service.findAccountById(id);
        return ResponseEntity.ok().body(account);
    }

    // GET ALL ACTIVE ACCOUNTS
    @GetMapping("/active")
    public ResponseEntity<List<AccountBaseDTO>> findActiveAccounts() {
        List<AccountBaseDTO> accounts = service.findActiveAccounts();
        return ResponseEntity.ok().body(accounts);
    }

    // GET ALL INACTIVE ACCOUNTS
    @GetMapping("/inactive")
    public ResponseEntity<List<AccountBaseDTO>> findInactiveAccounts() {
        List<AccountBaseDTO> accounts = service.findInactiveAccounts();
        return ResponseEntity.ok().body(accounts);
    }

    // GET BASE ACCOUNT BY ROLE(string)
    private Role parseRole(String str) {
        if (str == null) {
            return null;
        }
        // is str is not a value of Role throw exception
        try {
            return Role.valueOf(str.toUpperCase());
        } catch (IllegalArgumentException _) {
            return null;
        }
    }
 @GetMapping("/role/{role}")
    public ResponseEntity<?> findAccountsWithRole(@PathVariable String role) {
        Role _role = this.parseRole(role);
        if (_role == null){
            return ResponseEntity.badRequest().body("The role " + role + " does not exists.");
        }
        List<AccountBaseDTO> accounts = service.findAccountsWithRole(_role);
        return ResponseEntity.ok().body(accounts);
    }
    // GET BASE ACCOUNT BY EMAIL
    @GetMapping("/email/{email}")
    public ResponseEntity<?> findAccountWithEmail(@PathVariable String email) {
        if (email == null || !email.matches("^[^@]+@[^@]+\\.[^@]+$")) {
            return ResponseEntity.badRequest().body("Invalid email " + email + ".");
        }
        AccountBaseDTO account = service.findAccountByEmail(email);
        return ResponseEntity.ok().body(account);

    }

    // PUT ACTIVE/INACTIVE ACCOUNT(id)
    @PutMapping("/{id}/{isActive}")
    public ResponseEntity<?> switchAccountActive(@PathVariable Long id, @PathVariable Boolean isActive){
        if(isActive){
            return service.setAccountActive(id);
        }
        else{
            return service.setAccountInactive(id);
        }
    }

    // PUT UPDATE ACCOUNT
    @PutMapping()
    public ResponseEntity<AccountBaseDTO> updateAccount(@Valid @RequestBody AccountRequestDTO accountDTO) {
        AccountBaseDTO newAccount = service.updateAccount(accountDTO);
        // ResponseEntity.created(...)  => HTTP status 201 Created
        // URI.create("/api/v1/account/" + created.getId()) => E.g. /api/v1/account/42
        //.body(created) JSON DTO object.
        return ResponseEntity.ok(newAccount);
    }

    // CREATE ACCOUNT (object)
    // POST
    /*
    Body to sent.
    {
        "firstName": String,
            "lastName": String,
            "email": String,
            "telephone": String,
            "password": String,
            "role": Role.STUDENT
            "privacyPolicyAcceptedAt": true,
            "privacyPolicyVersion": "1.0"
    }
    */
    @PostMapping()
    public ResponseEntity<AccountBaseDTO> createAccount(@Valid @RequestBody AccountRequestDTO accountDTO) {
        AccountBaseDTO newAccount = service.createAccount(accountDTO);
        // ResponseEntity.created(...)  => HTTP status 201 Created
        // URI.create("/api/v1/account/" + created.getId()) => E.g. /api/v1/account/42
        //.body(created) JSON DTO object.
        return ResponseEntity.created(URI.create("/api/v1/account/" + newAccount.getId())).body(newAccount);
    }

    // UPDATE ACCOUNT (object)


}
