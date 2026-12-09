package de.muenchen.oss.appdash.backend.application.web.mapper;

import de.muenchen.oss.appdash.backend.application.db.model.TimelineEvent;
import de.muenchen.oss.appdash.backend.common.DateTimeMapper;
import de.muenchen.oss.appdash.backend.openapi.model.TimelineEventDTO;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

@Mapper(
    componentModel = MappingConstants.ComponentModel.SPRING,
    uses = {DateTimeMapper.class},
    unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface TimelineEventMapper {
  TimelineEventDTO toDto(TimelineEvent entity);

  List<TimelineEventDTO> toDtoList(List<TimelineEvent> entities);
}
