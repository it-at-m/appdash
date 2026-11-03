package de.muenchen.oss.appdash.backend.common;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.jspecify.annotations.Nullable;
import org.mapstruct.TargetType;
import org.springframework.stereotype.Component;

@Component
public class ReferenceMapper {
  @PersistenceContext private EntityManager entityManager;

  @Nullable public <T extends BaseLongEntity> T map(
      @Nullable final Long id, @TargetType final Class<T> type) {
    if (id == null) {
      return null;
    }
    return entityManager.getReference(type, id);
  }

  @Nullable public Long map(@Nullable final BaseLongEntity entity) {
    return entity != null ? entity.getId() : null;
  }
}
