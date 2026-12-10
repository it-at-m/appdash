package de.muenchen.oss.appdash.backend.application.web.mapper;

import de.muenchen.oss.appdash.backend.application.db.model.InfoMapping;
import de.muenchen.oss.appdash.backend.common.DateTimeMapper;
import de.muenchen.oss.appdash.backend.openapi.model.InfoMappingDTO;
import de.muenchen.oss.appdash.backend.openapi.model.InfoType;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Supplier;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

@Mapper(
    componentModel = MappingConstants.ComponentModel.SPRING,
    uses = {DateTimeMapper.class},
    nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
    unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface InfoMappingMapper {
  @IgnoreBaseEntityFields
  @Mapping(target = "sortOrder", ignore = true)
  @Mapping(target = "type", ignore = true)
  @Mapping(target = "app", ignore = true)
  @Mapping(target = "appProcess", ignore = true)
  @Mapping(target = "cosu", ignore = true)
  InfoMapping toEntity(InfoMappingDTO dto);

  @IgnoreBaseEntityFields
  @Mapping(target = "sortOrder", ignore = true)
  @Mapping(target = "type", ignore = true)
  @Mapping(target = "app", ignore = true)
  @Mapping(target = "appProcess", ignore = true)
  @Mapping(target = "cosu", ignore = true)
  void updateEntity(InfoMappingDTO dto, @MappingTarget InfoMapping entity);

  InfoMappingDTO toDto(InfoMapping infoMapping);

  static void bindAll(
      final Consumer<InfoMapping> ownerSetter,
      final Map<InfoType, Supplier<List<InfoMapping>>> groups) {
    groups.forEach((type, getter) -> bindOwner(getter.get(), type, ownerSetter));
  }

  static void bindOwner(
      final List<InfoMapping> infos, final InfoType type, final Consumer<InfoMapping> ownerSetter) {
    if (infos == null) {
      return;
    }
    for (final InfoMapping info : infos) {
      if (info != null) {
        info.setType(type);
        ownerSetter.accept(info);
      }
    }
  }

  default List<InfoMapping> toEntityList(final List<InfoMappingDTO> dtos) {
    if (dtos == null) {
      return new ArrayList<>();
    }
    final List<InfoMapping> result = new ArrayList<>(dtos.size());
    for (int i = 0; i < dtos.size(); i++) {
      final InfoMapping entity = toEntity(dtos.get(i));
      entity.setSortOrder(i);
      result.add(entity);
    }
    return result;
  }

  private static Map<Long, InfoMapping> indexById(final List<InfoMapping> items) {
    final Map<Long, InfoMapping> byId = new HashMap<>();
    for (final InfoMapping item : items) {
      if (item.getId() != null) {
        byId.put(item.getId(), item);
      }
    }
    return byId;
  }

  default List<InfoMapping> updateInfoMappings(
      final List<InfoMappingDTO> dtos, @MappingTarget final List<InfoMapping> target) {
    return mergeInfoMappings(dtos, target, false);
  }

  @Named("updateCommentMappings")
  default List<InfoMapping> updateCommentMappings(
      final List<InfoMappingDTO> dtos, @MappingTarget final List<InfoMapping> target) {
    return mergeInfoMappings(dtos, target, true);
  }

  private List<InfoMapping> mergeInfoMappings(
      final List<InfoMappingDTO> dtos,
      final List<InfoMapping> target,
      final boolean preserveExistingSortOrder) {
    final List<InfoMapping> managed = target != null ? target : new ArrayList<>();
    if (dtos == null) {
      return managed;
    }

    final Map<Long, InfoMapping> existingById = indexById(managed);
    final Set<Long> retainedIds = new HashSet<>();
    final List<InfoMapping> toAdd = new ArrayList<>();
    int maxSortOrder = managed.stream().mapToInt(InfoMapping::getSortOrder).max().orElse(-1);

    for (int i = 0; i < dtos.size(); i++) {
      final InfoMappingDTO dto = dtos.get(i);
      final Long dtoId = dto.getId();
      if (dtoId == null) {
        final InfoMapping created = toEntity(dto);
        if (preserveExistingSortOrder) {
          maxSortOrder += 1;
          created.setSortOrder(maxSortOrder);
        } else {
          created.setSortOrder(i);
        }
        toAdd.add(created);
      } else {
        final InfoMapping existing = existingById.get(dtoId);
        if (existing == null) {
          throw new IllegalArgumentException(
              "InfoMapping id " + dtoId + " does not belong to this entity");
        }
        updateEntity(dto, existing);
        if (!preserveExistingSortOrder) {
          existing.setSortOrder(i);
        }
        retainedIds.add(dtoId);
      }
    }

    managed.removeIf(item -> item.getId() != null && !retainedIds.contains(item.getId()));
    managed.addAll(toAdd);
    managed.sort((a, b) -> Integer.compare(a.getSortOrder(), b.getSortOrder()));
    return managed;
  }
}
