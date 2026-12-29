package com.pacsonmusicschool.backend.policy.schoolsetting;

import com.pacsonmusicschool.backend.common.exception.NotFoundException;
import com.pacsonmusicschool.backend.common.exception.builder.ErrorCode;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum SchoolSettingKey {

    CONSULTATION_DURATION_MINUTES("consultation_duration_minutes", 60, "Fixed at 60. Hourly availability rows depend on it. Do not change."),
    GROUP_DURATION_MINUTES("group_duration_minutes", 90, "Length of a group lesson, in minutes"),
    BOOKING_MIN_NOTICE_HOURS("booking_min_notice_hours", 48, "Minimum hours between booking and the start of a first consultation"),
    HOLD_MINUTES("hold_minutes", 15, "Minutes a slot or seat is held while the student pays"),
    CANCEL_HOURS_CONSULTATION("cancel_hours_consultation", 48, "Latest hours before a first consultation that a student can cancel for a full refund"),
    THEME_REFUND_DAYS_BEFORE_FIRST_LESSON("theme_refund_days_before_first_lesson", 7, "Latest days before the first lesson of a theme that a student can cancel for a full refund"),
    THEMES_PER_SUBJECT("themes_per_subject", 4, "Number of themes each new subject must have"),
    LESSONS_PER_THEME("lessons_per_theme", 4, "Number of lessons each theme must have"),
    THEME_PRICE_CENTS("theme_price_cents", 18500, "Price of one theme (all its lessons), in cents"),
    THEME_BUNDLE_PRICE_CENTS("theme_bundle_price_cents", 65500, "Price of a bundle (all themes of one subject), in cents"),
    CONSULTATION_PRICE_CENTS("consultation_price_cents", 6000, "Price of first consultation in cents");

    private final String key;
    private final int defaultValue;
    private final String description;

    //Compares the string input with the field in the enum
    public static SchoolSettingKey fromKey(String key) {
    for (SchoolSettingKey k : values()) {
        if (k.getKey().equals(key)) {
            return k;
        }
    }
    throw new NotFoundException(ErrorCode.SCHOOL_SETTING_NOT_FOUND, "Unknown setting: " + key);
}

}
