package de.muenchen.oss.appdash.backend.application.web.mapper;

import de.muenchen.oss.appdash.backend.application.db.model.InfoMapping;
import de.muenchen.oss.appdash.backend.openapi.model.InfoMappingDTO;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface InfoMappingMapper {
  InfoMapping toRecord(InfoMappingDTO dto);

  InfoMappingDTO toDto(InfoMapping infoMapping);
}
