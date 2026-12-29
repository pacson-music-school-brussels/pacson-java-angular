package com.pacsonmusicschool.backend.policy.schoolsetting;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/school-settings")
@RequiredArgsConstructor
public class SchoolSettingController {

    private final SchoolSettingService schoolSettingService;

    @GetMapping
    public List<SchoolSettingResponseDTO> getAll() {
        return schoolSettingService.getAll();
    }

    // TODO(auth): replace X-Account-Id header with the authenticated user
    @PutMapping("/{key}")
    public SchoolSettingResponseDTO update(
            @PathVariable String key,
            @RequestHeader("X-Account-Id") Long actingAccountId,
            @Valid @RequestBody SchoolSettingUpdateDTO request) {
                return schoolSettingService.update(
                    SchoolSettingKey.fromKey(key), request.value(), actingAccountId);
    }

}
