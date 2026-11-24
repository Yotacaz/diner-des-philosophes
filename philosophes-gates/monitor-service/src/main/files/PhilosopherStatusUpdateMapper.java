package com.philosophers;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper
public interface PhilosopherStatusUpdateMapper {
    PhilosopherStatusUpdateMapper INSTANCE = Mappers.getMapper(PhilosopherStatusUpdateMapper.class);

    @Mapping(target = "id", ignore = true)
    PhilosopherStatusUpdate toEntity(PhilosopheStatusUpdateDto dto);

    PhilosopheStatusUpdateDto toDto(PhilosopherStatusUpdate entity);
}
