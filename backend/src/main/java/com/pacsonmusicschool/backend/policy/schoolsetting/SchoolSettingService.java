package com.pacsonmusicschool.backend.policy.schoolsetting;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class SchoolSettingService {

    private final SchoolSettingRepository schoolSettingRepository;

    @Transactional(readOnly = true)
    public int getValue(SchoolSettingKey key) {
        return schoolSettingRepository.findBySettingKey(key.getKey())
            .map(SchoolSetting :: getSettingValue)
            .orElseThrow(() -> new IllegalStateException("School setting missing in the database: " + key.getKey()));
    }

}
