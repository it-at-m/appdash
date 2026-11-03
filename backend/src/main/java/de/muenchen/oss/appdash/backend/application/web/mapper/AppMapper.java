package de.muenchen.oss.appdash.backend.application.web.mapper;

import de.muenchen.oss.appdash.backend.application.db.model.App;
import de.muenchen.oss.appdash.backend.application.db.model.AppGroup;
import de.muenchen.oss.appdash.backend.application.db.model.Cosu;
import de.muenchen.oss.appdash.backend.common.BaseLongEntity;
import de.muenchen.oss.appdash.backend.common.DateTimeMapper;
import de.muenchen.oss.appdash.backend.openapi.model.AppDetailDTO;
import de.muenchen.oss.appdash.backend.openapi.model.AppSummaryDTO;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import org.mapstruct.AfterMapping;
import org.mapstruct.InheritConfiguration;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

@Mapper(
    componentModel = "spring",
    uses = {DateTimeMapper.class, AppProcessMapper.class},
    nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
    unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface AppMapper {
  @Mapping(target = "eKey", source = "EKey")
  AppSummaryDTO toSummaryDto(App entity);

  @Mapping(target = "eKey", source = "EKey")
  @Mapping(target = "cosuIds", source = "cosus")
  @Mapping(target = "appGroupIds", source = "appGroups")
  AppDetailDTO toDetailDto(App entity);

  @Mapping(target = "id", ignore = true)
  @Mapping(target = "timestampCreated", ignore = true)
  @Mapping(target = "timestampUpdated", ignore = true)
  @Mapping(target = "EKey", source = "eKey")
  @Mapping(target = "cosus", ignore = true)
  @Mapping(target = "appGroups", ignore = true)
  @Mapping(target = "imgInfos", ignore = true)
  @Mapping(target = "privacyInfos", ignore = true)
  App toEntity(AppDetailDTO dto);

  @InheritConfiguration(name = "toEntity")
  @Mapping(target = "appProcesses", ignore = true)
  void updateEntityFromDto(AppDetailDTO dto, @MappingTarget App entity);

  @AfterMapping
  default void linkProcesses(@MappingTarget App app) {
    if (app.getAppProcesses() != null) {
      app.getAppProcesses().forEach(process -> process.setApp(app));
    }
  }

  default List<Long> mapCosusToIds(Collection<Cosu> cosus) {
    if (cosus == null) {
      return List.of();
    }
    return cosus.stream()
        .filter(Objects::nonNull)
        .map(BaseLongEntity::getId)
        .filter(Objects::nonNull)
        .toList();
  }

  default List<Long> mapAppGroupsToIds(Collection<AppGroup> groups) {
    if (groups == null) {
      return List.of();
    }
    return groups.stream()
        .filter(Objects::nonNull)
        .map(BaseLongEntity::getId)
        .filter(Objects::nonNull)
        .toList();
  }
}
