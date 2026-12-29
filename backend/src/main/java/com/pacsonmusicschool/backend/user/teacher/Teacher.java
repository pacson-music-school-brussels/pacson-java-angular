package com.pacsonmusicschool.backend.user.teacher;

import java.time.Instant;
import java.util.Objects;

import com.pacsonmusicschool.backend.user.account.Account;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "teacher")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Teacher {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Setter(AccessLevel.NONE) //Because teachers account never changes
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "account_id", nullable = false, unique = true)
    private Account account;

    @Column(columnDefinition = "text")
    private String bio; 

    @Column(name = "profile_consent_at")
    private Instant profileConsentAt;

    @Column(nullable = false)
    private boolean active = true; 

    public Teacher(Account account) {
        this.account = Objects.requireNonNull(account);
    }

}
