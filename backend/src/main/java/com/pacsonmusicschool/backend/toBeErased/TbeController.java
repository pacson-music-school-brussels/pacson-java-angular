package com.pacsonmusicschool.backend.toBeErased;

import com.pacsonmusicschool.backend.user.account.Account;
import com.pacsonmusicschool.backend.user.account.AccountMapper;
import com.pacsonmusicschool.backend.user.account.AccountService;

import com.pacsonmusicschool.backend.user.account.DTOs.AccountBaseDTO;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@RestController
@RequestMapping("/api/v1/tbe")
@RequiredArgsConstructor
@Getter
public class TbeController {
    private final TbeService tbeService;
    private final AccountService accountService;
    private final AccountMapper accountMapper;

    // MATCHING REQUEST MAPPERS
    @GetMapping
    public List<AccountBaseDTO> tbe() {
        return accountService.findAllAccounts();
    }

    @GetMapping("/{id}")
    public AccountBaseDTO findAccountById(@PathVariable Long id) {
        return accountService.findAccountById(id);
    }

    @GetMapping("/me")
    public Account getAccount(@AuthenticationPrincipal Account account) {
        return account;
    }

    @GetMapping("/insert")
    public List<Tbe> insert() {
        Tbe tbe = new Tbe();
        String date = DateTimeFormatter.ISO_LOCAL_DATE.format(LocalDate.now());
        tbe.setName("tbe_" + date);
        tbeService.save(tbe);
        return tbeService.findAll();
    }
}
