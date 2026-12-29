package com.pacsonmusicschool.backend.policy.schoolsetting;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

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
    private final SchoolSettingService schoolSettingService;


    @Override
    @Transactional
    public void run(ApplicationArguments args) throws Exception {

        
        Set<String> existingKeys = schoolSettingRepository.findAll()
            .stream()
            .map(SchoolSetting :: getSettingKey)
            .collect(Collectors.toSet());

        Set<String> knownKeys = Arrays
            .stream(SchoolSettingKey.values())
            .map(SchoolSettingKey :: getKey)
            .collect(Collectors.toSet());

        Set<String> unknownKeys = new HashSet<>(existingKeys);
        unknownKeys.removeAll(knownKeys);

        if (!unknownKeys.isEmpty()) {
            throw new IllegalStateException("Unknown school settings in the database: " + unknownKeys);
        }

        int inserted = 0;

        for (SchoolSettingKey key : SchoolSettingKey.values()) {
            if (existingKeys.contains(key.getKey())) {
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
        
        log.info("TEMP hold_minutes = {}", schoolSettingService.getValue(SchoolSettingKey.HOLD_MINUTES));
        }

    }
