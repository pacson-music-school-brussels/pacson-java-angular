package com.pacsonmusicschool.backend.user.account;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AccountRepository extends JpaRepository<Account, Long> {
    List<Account> findByActiveTrue();
    List<Account> findByActiveFalse();
    List<Account> findByRole(Role role);
    Optional<Account> findByEmail(String email);
}
