package de.muenchen.oss.appdash.backend.application.service;

import de.muenchen.oss.appdash.backend.application.db.model.App;
import de.muenchen.oss.appdash.backend.application.db.model.App_;
import de.muenchen.oss.appdash.backend.application.db.repository.AppRepository;
import de.muenchen.oss.appdash.backend.application.exception.EntityNotFoundException;
import de.muenchen.oss.appdash.backend.application.exception.ForbiddenException;
import de.muenchen.oss.appdash.backend.application.service.filter.AppFilterSpecifications;
import de.muenchen.oss.appdash.backend.application.service.revision.RevisionPublisher;
import de.muenchen.oss.appdash.backend.application.web.mapper.AppMapper;
import de.muenchen.oss.appdash.backend.application.web.mapper.RevisionEventMapper;
import de.muenchen.oss.appdash.backend.common.revision.RevisionHistoryService;
import de.muenchen.oss.appdash.backend.openapi.model.AppDetailDTO;
import de.muenchen.oss.appdash.backend.openapi.model.AppSearchRequestDTO;
import de.muenchen.oss.appdash.backend.openapi.model.AppSummaryDTO;
import de.muenchen.oss.appdash.backend.openapi.model.FilterRuleDTO;
import de.muenchen.oss.appdash.backend.openapi.model.PageAppSummaryDTO;
import de.muenchen.oss.appdash.backend.openapi.model.PageRevisionEventDTO;
import de.muenchen.oss.appdash.backend.openapi.model.TargetType;
import de.muenchen.oss.appdash.backend.openapi.model.Visibility;
import de.muenchen.oss.appdash.backend.security.AuthUtils;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AppService {
  private final AppRepository appRepository;
  private final RevisionHistoryService revisionHistoryService;
  private final AppMapper appMapper;
  private final RevisionEventMapper revisionEventMapper;
  private final RevisionPublisher revisionPublisher;
  private final TimelineService timelineService;
  private final AuthUtils authUtils;

  @Transactional(readOnly = true)
  public PageAppSummaryDTO searchApps(final AppSearchRequestDTO request, final Pageable pageable) {
    final String q = request != null ? request.getQ() : null;
    final List<FilterRuleDTO> rules = request != null ? request.getRules() : List.of();
    final boolean privileged = authUtils.isPrivileged();
    assertFilterRulesAllowed(rules, privileged);

    final Set<Visibility> allowedVisibilities = authUtils.getAllowedVisibilities();
    log.debug(
        "Searching apps with query: '{}', rules: {}, allowedVisibilities: {} and pageable: {}",
        q,
        rules,
        allowedVisibilities,
        pageable);

    final Specification<App> spec =
        visibilitySpec(allowedVisibilities)
            .and(AppFilterSpecifications.withDynamicFilter(q, rules));
    final PageAppSummaryDTO result =
        appMapper.toPageSummaryDto(appRepository.findAll(spec, pageable));
    if (!privileged && result != null && result.getContent() != null) {
      result.getContent().forEach(AppService::redactPrivilegedSummaryFields);
    }
    return result;
  }

  private static void assertFilterRulesAllowed(
      final List<FilterRuleDTO> rules, final boolean privileged) {
    if (privileged || rules == null) {
      return;
    }
    for (final FilterRuleDTO rule : rules) {
      if (rule != null && AppFilterSpecifications.isPrivilegedField(rule.getField())) {
        throw new ForbiddenException(
            "Filter field " + rule.getField() + " requires privileged access");
      }
    }
  }

  private static void redactPrivilegedSummaryFields(final AppSummaryDTO dto) {
    if (dto != null) {
      dto.setPriority(null);
      dto.setVisibility(null);
    }
  }

  private static void redactPrivilegedDetailFields(final AppDetailDTO dto) {
    if (dto != null) {
      dto.setPriority(null);
      dto.setVisibility(null);
    }
  }

  /* package */ static Specification<App> visibilitySpec(
      final Set<Visibility> allowedVisibilities) {
    return (root, query, cb) -> {
      if (allowedVisibilities == null || allowedVisibilities.isEmpty()) {
        return cb.disjunction();
      }
      if (allowedVisibilities.size() == Visibility.values().length) {
        return cb.conjunction();
      }
      return root.get(App_.visibility).in(allowedVisibilities);
    };
  }

  @Transactional(readOnly = true)
  public AppDetailDTO getApp(final Long appId) {
    final App app =
        appRepository
            .findWithDetailsById(appId)
            .orElseThrow(() -> new EntityNotFoundException(App.class, appId));
    assertVisible(app);
    final AppDetailDTO dto = appMapper.toDetailDto(app);
    if (!authUtils.isPrivileged()) {
      redactPrivilegedDetailFields(dto);
    }
    return dto;
  }

  @Transactional
  public AppDetailDTO createApp(final AppDetailDTO requestDto) {
    final App app = appMapper.toEntity(requestDto);
    final App savedApp = appRepository.saveAndFlush(app);

    savedApp.getAppProcesses().forEach(timelineService::recordInitialStatus);
    revisionPublisher.publishAppCreated(savedApp.getId());
    final AppDetailDTO savedDto = appMapper.toDetailDto(savedApp);
    revisionPublisher.publishAppInitialDetails(savedDto);

    return savedDto;
  }

  @Transactional
  public AppDetailDTO updateApp(final Long appId, final AppDetailDTO requestDto) {
    final App app =
        appRepository
            .findWithDetailsById(appId)
            .orElseThrow(() -> new EntityNotFoundException(App.class, appId));

    final AppDetailDTO before = appMapper.toDetailDto(app);

    appMapper.updateEntityFromDto(requestDto, app);
    final App updatedApp = appRepository.saveAndFlush(app);
    final AppDetailDTO after = appMapper.toDetailDto(updatedApp);

    revisionPublisher.publishAppUpdated(before, after);

    return after;
  }

  @Transactional
  public void deleteApp(final Long appId) {
    final App app =
        appRepository
            .findById(appId)
            .orElseThrow(() -> new EntityNotFoundException(App.class, appId));
    appRepository.delete(app);

    revisionPublisher.publishAppDeleted(appId);
  }

  @Transactional(readOnly = true)
  public PageRevisionEventDTO getAppHistory(final Long appId, final Pageable pageable) {
    final App app =
        appRepository
            .findById(appId)
            .orElseThrow(() -> new EntityNotFoundException(App.class, appId));
    assertVisible(app);
    return revisionEventMapper.toPageDto(
        revisionHistoryService.getHistory(TargetType.APP.name(), appId, pageable));
  }

  private void assertVisible(final App app) {
    if (!authUtils.canViewVisibility(app.getVisibility())) {
      throw new EntityNotFoundException(App.class, app.getId());
    }
  }
}
