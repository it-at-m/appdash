package de.muenchen.oss.appdash.backend.application.web.mapper;

import de.muenchen.oss.appdash.backend.application.db.model.AppProcess;
import de.muenchen.oss.appdash.backend.application.db.model.InfoMapping;
import de.muenchen.oss.appdash.backend.common.DateTimeMapper;
import de.muenchen.oss.appdash.backend.openapi.model.AppProcessDetailDTO;
import de.muenchen.oss.appdash.backend.openapi.model.InfoMappingDTO;
import org.mapstruct.InheritConfiguration;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

@Mapper(
    componentModel = "spring",
    uses = {DateTimeMapper.class},
    nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
    unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface AppProcessMapper {
  AppProcessDetailDTO toDto(AppProcess entity);

  @Mapping(target = "id", ignore = true)
  @Mapping(target = "timestampCreated", ignore = true)
  @Mapping(target = "timestampUpdated", ignore = true)
  @Mapping(target = "app", ignore = true)
  AppProcess toEntity(AppProcessDetailDTO dto);

  @InheritConfiguration(name = "toEntity")
  void updateEntityFromDto(AppProcessDetailDTO dto, @MappingTarget AppProcess entity);

  InfoMapping toRecord(InfoMappingDTO dto);

  InfoMappingDTO toDto(InfoMapping infoMapping);
}
