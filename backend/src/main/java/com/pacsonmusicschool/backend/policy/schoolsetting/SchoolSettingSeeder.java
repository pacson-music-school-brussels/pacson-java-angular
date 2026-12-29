package com.pacsonmusicschool.backend.policy.schoolsetting;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class SchoolSettingSeeder implements ApplicationRunner {

    private final SchoolSettingRepository schoolSettingRepository;

    @Override
    @Transactional
    public void run(ApplicationArguments args) throws Exception {
        int inserted = 0;

        for (SchoolSettingKey key : SchoolSettingKey.values()) {
            if (schoolSettingRepository.findBySettingKey(key.getKey()).isPresent()) {
                continue;
            }

            SchoolSetting setting = new SchoolSetting();
            setting.setSettingKey(key.getKey());
            setting.setSettingValue(key.getDefaultValue());
            setting.setDescription(key.getDescription());
            schoolSettingRepository.save(setting);
            inserted++;
        }

        log.info("School Setting Seeded: {} inserted, {} already present", inserted, SchoolSettingKey.values().length - inserted);
        
        
    }



}
