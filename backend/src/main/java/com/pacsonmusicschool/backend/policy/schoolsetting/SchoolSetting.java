package com.pacsonmusicschool.backend.policy.schoolsetting;

import java.time.Instant;

import org.hibernate.annotations.UpdateTimestamp;

import com.pacsonmusicschool.backend.user.account.Account;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Min;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "school_setting")
@Getter
@Setter
@NoArgsConstructor
public class SchoolSetting {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "setting_key", nullable = false, unique = true, length = 100)
    private String settingKey;
    
    @Column(name = "setting_value", nullable = false)
    @Min(value = 0, message = "Setting value must be 0 or more")
    private int settingValue;
    
    @Column(columnDefinition = "text")
    private String description;

    @Column(name = "updated_at", nullable = false)
    @UpdateTimestamp
    private Instant updatedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "updated_by_account_id")
    private Account updated_by_account_id;

}
