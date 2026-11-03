package de.muenchen.oss.appdash.backend.application.db.repository;

import de.muenchen.oss.appdash.backend.application.db.model.AppProcess;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.history.RevisionRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AppProcessRepository
    extends JpaRepository<AppProcess, Long>, RevisionRepository<AppProcess, Long, Integer> {
  @EntityGraph(attributePaths = {"clientInfos"})
  List<AppProcess> findByAppId(Long appId);

  @EntityGraph(attributePaths = {"clientInfos"})
  Optional<AppProcess> findByIdAndAppId(Long id, Long appId);
}
