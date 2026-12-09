package de.muenchen.oss.appdash.backend.application.db.repository;

import de.muenchen.oss.appdash.backend.application.db.model.AppProcess;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AppProcessRepository extends JpaRepository<AppProcess, Long> {
  List<AppProcess> findByAppId(Long appId);

  Optional<AppProcess> findByIdAndAppId(Long id, Long appId);

  boolean existsByIdAndAppId(Long id, Long appId);
}
