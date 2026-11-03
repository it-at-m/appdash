package de.muenchen.oss.appdash.backend.application.service;

import de.muenchen.oss.appdash.backend.application.db.model.App;
import de.muenchen.oss.appdash.backend.application.db.model.RevisionUser;
import de.muenchen.oss.appdash.backend.application.db.repository.AppRepository;
import de.muenchen.oss.appdash.backend.application.exception.EntityNotFoundException;
import de.muenchen.oss.appdash.backend.application.web.mapper.AppMapper;
import de.muenchen.oss.appdash.backend.openapi.model.AppDetailDTO;
import de.muenchen.oss.appdash.backend.openapi.model.AppRevisionDTO;
import de.muenchen.oss.appdash.backend.openapi.model.AppSummaryDTO;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.history.Revision;
import org.springframework.data.history.Revisions;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
@RequiredArgsConstructor
public class AppService {
  private final AppRepository appRepository;
  private final AppMapper appMapper;

  @Transactional(readOnly = true)
  public Page<AppSummaryDTO> getAllApps(final int page, final int size) {
    log.debug("Fetching page {} of apps (size: {})", page, size);
    final Pageable pageable = PageRequest.of(page, size, Sort.by("name").ascending());

    return appRepository.findAll(pageable).map(appMapper::toSummaryDto);
  }

  @Transactional(readOnly = true)
  public AppDetailDTO getApp(final Long appId) {
    log.debug("Retrieving app details for ID: {}", appId);

    final App app =
        appRepository
            .findWithAllDetailsById(appId)
            .orElseThrow(() -> new EntityNotFoundException(App.class, appId));

    return appMapper.toDetailDto(app);
  }

  @Transactional
  public AppDetailDTO createApp(final AppDetailDTO requestDto) {
    log.debug("Creating new app: {}", requestDto.getName());

    final App app = appMapper.toEntity(requestDto);
    final App savedApp = appRepository.save(app);

    return appMapper.toDetailDto(savedApp);
  }

  @Transactional
  public AppDetailDTO updateApp(final Long appId, final AppDetailDTO requestDto) {
    log.debug("Updating app with ID: {}", appId);

    final App app =
        appRepository
            .findWithAllDetailsById(appId)
            .orElseThrow(() -> new EntityNotFoundException(App.class, appId));

    appMapper.updateEntityFromDto(requestDto, app);

    final App updatedApp = appRepository.save(app);
    return appMapper.toDetailDto(updatedApp);
  }

  @Transactional
  public void deleteApp(final Long appId) {
    log.debug("Deleting app with ID: {}", appId);

    final App app =
        appRepository
            .findById(appId)
            .orElseThrow(() -> new EntityNotFoundException(App.class, appId));

    appRepository.delete(app);
  }

  @Transactional(readOnly = true)
  public List<AppRevisionDTO> getAppHistory(final Long appId) {
    log.debug("Retrieving revision history for app ID: {}", appId);

    if (!appRepository.existsById(appId)) {
      throw new EntityNotFoundException(App.class, appId);
    }

    final Revisions<Integer, App> revisions = appRepository.findRevisions(appId);
    return revisions.getContent().stream().map(this::mapToRevisionDto).toList();
  }

  private AppRevisionDTO mapToRevisionDto(final Revision<Integer, App> revision) {
    final RevisionUser customRev = revision.getMetadata().getDelegate();

    final AppRevisionDTO dto = new AppRevisionDTO();
    dto.setRevisionId(revision.getRequiredRevisionNumber());
    dto.setRevisionTimestamp(
        OffsetDateTime.ofInstant(
            revision.getMetadata().getRequiredRevisionInstant(), ZoneOffset.UTC));
    dto.setRevisionType(
        AppRevisionDTO.RevisionTypeEnum.fromValue(revision.getMetadata().getRevisionType().name()));
    dto.setUsername(customRev.getUsername());
    dto.setEntity(appMapper.toDetailDto(revision.getEntity()));

    return dto;
  }
}
