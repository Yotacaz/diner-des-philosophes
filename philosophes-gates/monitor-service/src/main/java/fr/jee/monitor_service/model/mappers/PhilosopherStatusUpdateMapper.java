package fr.jee.monitor_service.model.mappers;

import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import fr.jee.monitor_service.model.PhilosopheStatusUpdateDto;
import fr.jee.monitor_service.model.PhilosopherStatusUpdate;

@Mapper
public interface PhilosopherStatusUpdateMapper {
    final PhilosopherStatusUpdateMapper INSTANCE = Mappers.getMapper(PhilosopherStatusUpdateMapper.class);

    PhilosopherStatusUpdate toEntity(PhilosopheStatusUpdateDto dto);

    PhilosopheStatusUpdateDto toDto(PhilosopherStatusUpdate entity);

}
