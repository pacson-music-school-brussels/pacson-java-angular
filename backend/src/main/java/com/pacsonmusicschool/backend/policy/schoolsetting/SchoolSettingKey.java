package com.pacsonmusicschool.backend.policy.schoolsetting;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum SchoolSettingKey {
    SLOT_STEP_MINUTES("slot_step_minutes", 15, "Step in minutes between bookable slots"),
    CONSULTATION_DURATION_MINUTES("consultation_duration_minutes", 60, "Duration of first consultation"),
    GROUP_DURATION_MINUTES("group_duration_minutes", 90, "Duration of a group lesson");

    private final String key;
    private final int defaultValue;
    private final String description;


}
