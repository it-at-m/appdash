package de.muenchen.oss.appdash.backend.application.web.mapper;

import de.muenchen.oss.appdash.backend.application.db.model.AppProcess;
import de.muenchen.oss.appdash.backend.common.DateTimeMapper;
import de.muenchen.oss.appdash.backend.openapi.model.AppProcessDetailDTO;
import de.muenchen.oss.appdash.backend.openapi.model.InfoType;
import java.util.Map;
import org.mapstruct.AfterMapping;
import org.mapstruct.BeanMapping;
import org.mapstruct.CollectionMappingStrategy;
import org.mapstruct.InheritConfiguration;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

@Mapper(
    componentModel = MappingConstants.ComponentModel.SPRING,
    uses = {DateTimeMapper.class, InfoMappingMapper.class},
    collectionMappingStrategy = CollectionMappingStrategy.TARGET_IMMUTABLE,
    nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
    unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface AppProcessMapper {
  AppProcessDetailDTO toDto(AppProcess entity);

  @IgnoreBaseEntityFields
  @Mapping(target = "app", ignore = true)
  @Mapping(target = "mdm", ignore = true)
  @Mapping(target = "trend", ignore = true)
  AppProcess toEntity(AppProcessDetailDTO dto);

  @InheritConfiguration(name = "toEntity")
  @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.SET_TO_NULL)
  @Mapping(target = "commentInfos", qualifiedByName = "updateCommentMappings")
  void updateEntityFromDto(AppProcessDetailDTO dto, @MappingTarget AppProcess entity);

  @AfterMapping
  default void linkInfos(@MappingTarget final AppProcess process) {
    bindAllInfos(process);
  }

  static void bindAllInfos(final AppProcess process) {
    InfoMappingMapper.bindAll(
        info -> info.setAppProcess(process),
        Map.of(
            InfoType.CUSTOMER, process::getCustomerInfos,
            InfoType.URL, process::getUrlInfos,
            InfoType.RSM_KEY, process::getRsmKeyInfos,
            InfoType.COMMENT, process::getCommentInfos,
            InfoType.LICENSE, process::getLicenseInfos,
            InfoType.CLOUD, process::getCloudInfos,
            InfoType.AI, process::getAiInfos,
            InfoType.CLIENT, process::getClientInfos,
            InfoType.ORIGIN, process::getOriginInfos));
  }
}
