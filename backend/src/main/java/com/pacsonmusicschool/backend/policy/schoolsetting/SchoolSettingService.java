package com.pacsonmusicschool.backend.policy.schoolsetting;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.pacsonmusicschool.backend.common.exception.BusinessRuleException;
import com.pacsonmusicschool.backend.common.exception.NotFoundException;
import com.pacsonmusicschool.backend.common.exception.builder.ErrorCode;
import com.pacsonmusicschool.backend.user.account.Account;
import com.pacsonmusicschool.backend.user.account.AccountRepository;
import com.pacsonmusicschool.backend.user.account.Role;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class SchoolSettingService {

    private final SchoolSettingRepository schoolSettingRepository;
    private final AccountRepository accountRepository;
    private final SchoolSettingMapper schoolSettingMapper;

    //To remove a setting for good, first delete the enum then drop the row by hand (otherwise the seeder will keep rewritting it)
    //Setting is made to avoid deletion as a lot of the code will be depending on it

    @Transactional(readOnly = true)
    public int getValue(SchoolSettingKey key) {
        return schoolSettingRepository.findBySettingKey(key.getKey())
            .map(SchoolSetting :: getSettingValue)
            .orElseThrow(() -> new IllegalStateException("School setting missing in the database: " + key.getKey()));
    }

    @Transactional(readOnly = true)
    public List<SchoolSettingResponseDTO> getAll() {
        return schoolSettingMapper.toDtoList(schoolSettingRepository.findAll());
    }

    @Transactional
    public SchoolSettingResponseDTO update(SchoolSettingKey key, int newValue, Long actingAccountId) {
        Account admin = accountRepository.findById(actingAccountId).orElseThrow(() -> new NotFoundException(ErrorCode.ACCOUNT_NOT_FOUND, "Account not found"));
        if (admin.getRole() != Role.ADMIN || !Boolean.TRUE.equals(admin.getActive())) {
            throw new BusinessRuleException(ErrorCode.ACCOUNT_NOT_ADMIN, "To update a setting you need to be an admin");
        }

        SchoolSetting setting = schoolSettingRepository.findBySettingKey(key.getKey()).orElseThrow(() -> new IllegalStateException("Missing setting: " + key.getKey()));
        setting.setSettingValue(newValue);
        setting.setUpdatedBy(admin);

        schoolSettingRepository.saveAndFlush(setting);


        // TODO(audit): write audit_log row (old value, new value, admin id)

        return schoolSettingMapper.toDto(setting);
    }

}




