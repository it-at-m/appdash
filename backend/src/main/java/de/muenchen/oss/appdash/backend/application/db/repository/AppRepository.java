package de.muenchen.oss.appdash.backend.application.db.repository;

import de.muenchen.oss.appdash.backend.application.db.model.App;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface AppRepository extends JpaRepository<App, Long>, JpaSpecificationExecutor<App> {

  @EntityGraph(attributePaths = {"appProcesses"})
  Optional<App> findWithAppProcessesById(Long id);

  @EntityGraph(attributePaths = {"appProcesses", "cosus", "appGroups"})
  Optional<App> findWithDetailsById(Long id);
}
