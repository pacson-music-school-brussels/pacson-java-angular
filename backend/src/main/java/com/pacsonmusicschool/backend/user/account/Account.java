package com.pacsonmusicschool.backend.user.account;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

@Entity
@Table(name = "account")
@Getter
@Setter
@NoArgsConstructor
public class Account {
    // PRIMARY KEY
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="id")
    private Long id;

    // EMAIL (varchar(150), NOT NULL)
    @NotBlank(message="Email is required")
    @Email
    @Column(name="email", unique=true, nullable=false, length=150)
    private String email;

    // EMAIL VERIFIED AT (TIMESTAMPTZ, nullable)
    @Column(name="email_verified_at")
    private Instant emailVerifiedAt;

    // FIRST NAME (varchar(100), NOT NULL)
    @NotBlank(message="First name is required")
    @Column(name="first_name", nullable=false, length=100)
    private String firstName;

    // LAST NAME (varchar(100), NOT NULL)
    @NotBlank(message="Last name is required")
    @Column(name="last_name", nullable=false, length=100)
    private String lastName;

    // PASSWORD (varchar(255))
    // @NotBlank(message="Password is required")
    @Column(name="password", length=255)
    private String password;

    // TELEPHONE (varchar(30), nullable)
    // => according to me must be required.
    @NotBlank
    @Pattern(regexp = "^\\+?\\d{8,15}$")
    @Column(name="telephone", length=32)
    private String telephone;

    // PROFILE URL (varchar(150) , nullable)
    @Column(name="profile_url", length=150)
    private String profileUrl;

    // ROLE (varchar(20), NOT NULL, STUDENT/TEACHER/ADMIN, default STUDENT)
    @Enumerated(EnumType.STRING)
    @Column(name="role", nullable=false, length=50)
    private Role role = Role.STUDENT;

    // ACTIVE (boolean, NOT NULL, default true)
    @Column(name="active", nullable=false)
    private Boolean active = true;
    //  => on registration this account is not active as long as the email is not verified.

    // CREATED AT (TIMESTAMPTZ, NOT NULL)
    @CreationTimestamp
    @Column(name="created_at", nullable=false, updatable = false)
    private Instant createdAt;

    // UPDATED AT (TIMESTAMPTZ, NOT NULL)
    // Instant => NULL by default.
    @UpdateTimestamp
    @Column(name="updated_at", nullable = false)
    private Instant updatedAt;

    // LAST LOGIN AT (TIMESTAMPTZ, nullable)
    @Column(name="last_login_at")
    private Instant lastLoginAt;

    // ANONYMIZED AT (TIMESTAMPTZ, nullable)
    // Instant => NULL by default.
    @Column(name="anonymized_at")
    private Instant anonymizedAt;

    // privacy_policy_accepted_at (TIMESTAMPTZ, nullable)
    // Instant => NULL by default.
    @Column(name="privacy_policy_accepted_at")
    private Instant privacyPolicyAcceptedAt;
    // privacy_policy_version (varchar(30), nullable)
    // => usefull ?
    @Column(name="privacy_policy_version")
    private String privacyPolicyVersion;

    public Account(String firstName, String lastName, String telephone, String email, Role role){
        this.firstName = firstName;
        this.lastName = lastName;
        this.telephone = telephone;
        this.email = email;
        this.role = role;
    }

}
