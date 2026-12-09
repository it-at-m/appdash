package de.muenchen.oss.appdash.backend.application.service;

import de.muenchen.oss.appdash.backend.application.db.model.App;
import de.muenchen.oss.appdash.backend.application.db.model.AppProcess;
import de.muenchen.oss.appdash.backend.application.db.repository.AppProcessRepository;
import de.muenchen.oss.appdash.backend.application.db.repository.AppRepository;
import de.muenchen.oss.appdash.backend.application.exception.EntityNotFoundException;
import de.muenchen.oss.appdash.backend.application.service.revision.RevisionDiffHelper;
import de.muenchen.oss.appdash.backend.application.service.revision.RevisionPublisher;
import de.muenchen.oss.appdash.backend.application.web.mapper.AppProcessMapper;
import de.muenchen.oss.appdash.backend.openapi.model.AppProcessDetailDTO;
import de.muenchen.oss.appdash.backend.openapi.model.ChangeDTO;
import de.muenchen.oss.appdash.backend.openapi.model.Status;
import de.muenchen.oss.appdash.backend.openapi.model.TimelineEventDTO;
import java.util.List;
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
  private final TimelineService timelineService;
  private final RevisionPublisher revisionPublisher;

  @Transactional
  public AppProcessDetailDTO createProcess(final Long appId, final AppProcessDetailDTO requestDto) {
    log.debug("Creating new process for app ID: {}", appId);

    final App app =
        appRepository
            .findById(appId)
            .orElseThrow(() -> new EntityNotFoundException(App.class, appId));

    final AppProcess process = appProcessMapper.toEntity(requestDto);
    process.setApp(app);

    final AppProcess saved = appProcessRepository.saveAndFlush(process);
    timelineService.recordInitialStatus(saved);
    final AppProcessDetailDTO savedDto = appProcessMapper.toDto(saved);
    revisionPublisher.publishProcessCreated(appId, savedDto);

    return savedDto;
  }

  @Transactional
  public AppProcessDetailDTO updateProcess(
      final Long appId, final Long processId, final AppProcessDetailDTO requestDto) {
    log.debug("Updating process ID {} for app ID: {}", processId, appId);

    final AppProcess process =
        appProcessRepository
            .findByIdAndAppId(processId, appId)
            .orElseThrow(() -> new EntityNotFoundException(AppProcess.class, processId));

    final Status previousStatus = process.getStatus();
    final AppProcessDetailDTO before = appProcessMapper.toDto(process);

    appProcessMapper.updateEntityFromDto(requestDto, process);
    timelineService.syncStatusTimeline(process, previousStatus, process.getStatus());

    final AppProcess updated = appProcessRepository.saveAndFlush(process);
    final AppProcessDetailDTO after = appProcessMapper.toDto(updated);

    revisionPublisher.publishProcessUpdated(appId, before, after);

    return after;
  }

  @Transactional
  public void deleteProcess(final Long appId, final Long processId) {
    log.debug("Deleting process ID {} for app ID: {}", processId, appId);

    final AppProcess process =
        appProcessRepository
            .findByIdAndAppId(processId, appId)
            .orElseThrow(() -> new EntityNotFoundException(AppProcess.class, processId));

    final List<ChangeDTO> changes = RevisionDiffHelper.processDeleted(process);
    appProcessRepository.delete(process);

    revisionPublisher.publishProcessDeleted(appId, changes);
  }

  @Transactional(readOnly = true)
  public List<TimelineEventDTO> getProcessTimeline(final Long appId, final Long processId) {
    if (!appProcessRepository.existsByIdAndAppId(processId, appId)) {
      throw new EntityNotFoundException(AppProcess.class, processId);
    }
    return timelineService.getProcessTimeline(processId);
  }
}
