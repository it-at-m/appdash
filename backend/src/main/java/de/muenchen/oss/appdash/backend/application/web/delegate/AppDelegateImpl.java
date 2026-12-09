package de.muenchen.oss.appdash.backend.application.web.delegate;

import de.muenchen.oss.appdash.backend.application.db.model.App_;
import de.muenchen.oss.appdash.backend.application.service.AppService;
import de.muenchen.oss.appdash.backend.application.service.util.PageableUtil;
import de.muenchen.oss.appdash.backend.openapi.api.AppsApiDelegate;
import de.muenchen.oss.appdash.backend.openapi.model.AppDetailDTO;
import de.muenchen.oss.appdash.backend.openapi.model.AppSearchRequestDTO;
import de.muenchen.oss.appdash.backend.openapi.model.PageAppSummaryDTO;
import de.muenchen.oss.appdash.backend.openapi.model.PageRevisionEventDTO;
import de.muenchen.oss.appdash.backend.security.Authorities;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@PreAuthorize(Authorities.USER)
public class AppDelegateImpl implements AppsApiDelegate {
  private static final Set<String> ALLOWED_APP_SORT_FIELDS =
      Set.of(App_.NAME, App_.TIMESTAMP_CREATED, App_.TIMESTAMP_UPDATED, App_.ID);

  private final AppService appService;

  @Override
  public ResponseEntity<PageAppSummaryDTO> searchApps(
      final AppSearchRequestDTO appSearchRequestDTO,
      final Integer page,
      final Integer size,
      final String sort) {
    final Pageable pageable =
        PageableUtil.toPageable(page, size, sort, App_.NAME, ALLOWED_APP_SORT_FIELDS);
    return ResponseEntity.ok(appService.searchApps(appSearchRequestDTO, pageable));
  }

  @Override
  public ResponseEntity<AppDetailDTO> getAppById(final Long id) {
    return ResponseEntity.ok(appService.getApp(id));
  }

  @Override
  @PreAuthorize(Authorities.ADMIN)
  public ResponseEntity<AppDetailDTO> createApp(final AppDetailDTO appDetailDTO) {
    final AppDetailDTO response = appService.createApp(appDetailDTO);
    return ResponseEntity.status(HttpStatus.CREATED).body(response);
  }

  @Override
  @PreAuthorize(Authorities.ADMIN)
  public ResponseEntity<AppDetailDTO> updateApp(final Long id, final AppDetailDTO appDetailDTO) {
    return ResponseEntity.ok(appService.updateApp(id, appDetailDTO));
  }

  @Override
  @PreAuthorize(Authorities.ADMIN)
  public ResponseEntity<Void> deleteApp(final Long id) {
    appService.deleteApp(id);
    return ResponseEntity.noContent().build();
  }

  @Override
  @PreAuthorize(Authorities.BETRIEB)
  public ResponseEntity<PageRevisionEventDTO> getAppHistory(
      final Long id, final Integer page, final Integer size) {
    final Pageable pageable = PageableUtil.toPageable(page, size, App_.ID, Sort.Direction.DESC);
    return ResponseEntity.ok(appService.getAppHistory(id, pageable));
  }
}
