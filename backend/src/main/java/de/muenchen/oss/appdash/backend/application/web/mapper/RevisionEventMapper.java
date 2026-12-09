package de.muenchen.oss.appdash.backend.application.web.mapper;

import de.muenchen.oss.appdash.backend.application.service.util.PageableUtil;
import de.muenchen.oss.appdash.backend.common.DateTimeMapper;
import de.muenchen.oss.appdash.backend.common.revision.AuditChange;
import de.muenchen.oss.appdash.backend.common.revision.RevisionEvent;
import de.muenchen.oss.appdash.backend.openapi.model.ChangeDTO;
import de.muenchen.oss.appdash.backend.openapi.model.PageRevisionEventDTO;
import de.muenchen.oss.appdash.backend.openapi.model.RevisionEventDTO;
import de.muenchen.oss.appdash.backend.openapi.model.TargetType;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;
import org.springframework.data.domain.Page;

@Mapper(
    componentModel = MappingConstants.ComponentModel.SPRING,
    uses = {DateTimeMapper.class},
    unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface RevisionEventMapper {

  @Mapping(target = "revisionId", source = "id")
  @Mapping(target = "revisionTimestamp", source = "timestampCreated")
  RevisionEventDTO toDto(RevisionEvent entity);

  default ChangeDTO toChangeDto(final AuditChange change) {
    if (change == null) {
      return null;
    }
    return new ChangeDTO(TargetType.fromValue(change.targetType()), change.action())
        .targetId(change.targetId())
        .targetLabel(change.targetLabel())
        .field(change.field())
        .oldValue(change.oldValue())
        .newValue(change.newValue());
  }

  default PageRevisionEventDTO toPageDto(final Page<RevisionEvent> page) {
    return PageableUtil.toPageDto(page, this::toDto, PageRevisionEventDTO::new);
  }
}
