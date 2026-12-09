package de.muenchen.oss.appdash.backend.application.web.mapper;

import de.muenchen.oss.appdash.backend.application.db.model.App;
import de.muenchen.oss.appdash.backend.application.service.util.PageableUtil;
import de.muenchen.oss.appdash.backend.common.DateTimeMapper;
import de.muenchen.oss.appdash.backend.common.ReferenceMapper;
import de.muenchen.oss.appdash.backend.openapi.model.AppDetailDTO;
import de.muenchen.oss.appdash.backend.openapi.model.AppSummaryDTO;
import de.muenchen.oss.appdash.backend.openapi.model.InfoType;
import de.muenchen.oss.appdash.backend.openapi.model.PageAppSummaryDTO;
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
import org.springframework.data.domain.Page;

@Mapper(
    componentModel = MappingConstants.ComponentModel.SPRING,
    uses = {
      DateTimeMapper.class,
      AppProcessMapper.class,
      InfoMappingMapper.class,
      ReferenceMapper.class
    },
    collectionMappingStrategy = CollectionMappingStrategy.TARGET_IMMUTABLE,
    nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
    unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface AppMapper {

  AppSummaryDTO toSummaryDto(App entity);

  default PageAppSummaryDTO toPageSummaryDto(final Page<App> page) {
    return PageableUtil.toPageDto(page, this::toSummaryDto, PageAppSummaryDTO::new);
  }

  @Mapping(target = "cosuIds", source = "cosus")
  @Mapping(target = "appGroupIds", source = "appGroups")
  AppDetailDTO toDetailDto(App entity);

  @IgnoreBaseEntityFields
  @Mapping(target = "cosus", source = "cosuIds")
  @Mapping(target = "appGroups", source = "appGroupIds")
  @Mapping(target = "creator", ignore = true)
  @Mapping(target = "img", ignore = true)
  @Mapping(target = "privacyPolicy", ignore = true)
  @Mapping(target = "website", ignore = true)
  @Mapping(target = "imgInfos", ignore = true)
  @Mapping(target = "privacyInfos", ignore = true)
  App toEntity(AppDetailDTO dto);

  @InheritConfiguration(name = "toEntity")
  @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.SET_TO_NULL)
  @Mapping(target = "appProcesses", ignore = true)
  @Mapping(
      target = "cosus",
      source = "cosuIds",
      nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
  @Mapping(
      target = "appGroups",
      source = "appGroupIds",
      nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
  void updateEntityFromDto(AppDetailDTO dto, @MappingTarget App entity);

  @AfterMapping
  default void linkChildren(@MappingTarget final App app) {
    InfoMappingMapper.bindAll(
        info -> info.setApp(app),
        Map.of(
            InfoType.CUSTOMER, app::getCustomerInfos,
            InfoType.URL, app::getUrlInfos,
            InfoType.IMG, app::getImgInfos,
            InfoType.PRIVACY, app::getPrivacyInfos));

    if (app.getAppProcesses() != null) {
      app.getAppProcesses()
          .forEach(
              process -> {
                process.setApp(app);
                AppProcessMapper.bindAllInfos(process);
              });
    }
  }
}
