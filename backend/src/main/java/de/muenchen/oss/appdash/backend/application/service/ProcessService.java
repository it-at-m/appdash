package de.muenchen.oss.appdash.backend.application.service;

import de.muenchen.oss.appdash.backend.application.db.model.App;
import de.muenchen.oss.appdash.backend.application.db.model.AppProcess;
import de.muenchen.oss.appdash.backend.application.db.repository.AppProcessRepository;
import de.muenchen.oss.appdash.backend.application.db.repository.AppRepository;
import de.muenchen.oss.appdash.backend.application.exception.EntityNotFoundException;
import de.muenchen.oss.appdash.backend.application.web.mapper.AppProcessMapper;
import de.muenchen.oss.appdash.backend.openapi.model.AppProcessDetailDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
@RequiredArgsConstructor
public class ProcessService {
  private final AppRepository appRepository;
  private final AppProcessRepository appProcessRepository;
  private final AppProcessMapper appProcessMapper;

  @Transactional
  public AppProcessDetailDTO createProcess(final Long appId, final AppProcessDetailDTO requestDto) {
    log.debug("Creating new process for app ID: {}", appId);

    final App app =
        appRepository
            .findById(appId)
            .orElseThrow(() -> new EntityNotFoundException(App.class, appId));

    final AppProcess process = appProcessMapper.toEntity(requestDto);
    process.setApp(app);

    final AppProcess saved = appProcessRepository.save(process);
    return appProcessMapper.toDto(saved);
  }

  @Transactional
  public AppProcessDetailDTO updateProcess(
      final Long appId, final Long processId, final AppProcessDetailDTO requestDto) {
    log.debug("Updating process ID {} for app ID: {}", processId, appId);

    final AppProcess process =
        appProcessRepository
            .findByIdAndAppId(processId, appId)
            .orElseThrow(() -> new EntityNotFoundException(AppProcess.class, processId));

    appProcessMapper.updateEntityFromDto(requestDto, process);
    final AppProcess updated = appProcessRepository.save(process);
    return appProcessMapper.toDto(updated);
  }

  @Transactional
  public void deleteProcess(final Long appId, final Long processId) {
    log.debug("Deleting process ID {} for app ID: {}", processId, appId);

    final AppProcess process =
        appProcessRepository
            .findByIdAndAppId(processId, appId)
            .orElseThrow(() -> new EntityNotFoundException(AppProcess.class, processId));

    appProcessRepository.delete(process);
  }
}
