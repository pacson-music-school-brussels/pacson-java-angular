package com.pacsonmusicschool.backend.policy.schoolsetting;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface SchoolSettingRepository extends JpaRepository<SchoolSetting, Long> {

    Optional <SchoolSetting> findBySettingKey(String settingKey);

}
