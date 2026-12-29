package com.pacsonmusicschool.backend.policy.schoolsetting;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface SchoolSettingMapper {

    @Mapping(source = "settingKey", target = "key")
    @Mapping(source = "settingValue", target = "value")
    SchoolSettingResponseDTO toDto(SchoolSetting setting);

    List<SchoolSettingResponseDTO> toDtoList(List<SchoolSetting> settings);
    
} 

