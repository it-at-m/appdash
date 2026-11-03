package de.muenchen.oss.appdash.backend.application.web.delegate;

import de.muenchen.oss.appdash.backend.application.service.AppService;
import de.muenchen.oss.appdash.backend.openapi.api.AppsApiDelegate;
import de.muenchen.oss.appdash.backend.openapi.model.AppDetailDTO;
import de.muenchen.oss.appdash.backend.openapi.model.AppRevisionDTO;
import de.muenchen.oss.appdash.backend.openapi.model.AppSummaryDTO;
import de.muenchen.oss.appdash.backend.security.Authorities;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@PreAuthorize(Authorities.USER)
public class AppDelegateImpl implements AppsApiDelegate {
  private final AppService appService;

  @Override
  public ResponseEntity<List<AppSummaryDTO>> getAllApps(final Integer page, final Integer size) {
    final int pageIndex = page != null ? page : 0;
    final int pageSize = size != null ? size : 20;

    final Page<AppSummaryDTO> dtoPage = appService.getAllApps(pageIndex, pageSize);

    return ResponseEntity.ok()
        .header("X-Total-Count", String.valueOf(dtoPage.getTotalElements()))
        .header("X-Total-Pages", String.valueOf(dtoPage.getTotalPages()))
        .body(dtoPage.getContent());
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
  @PreAuthorize(Authorities.ADMIN)
  public ResponseEntity<List<AppRevisionDTO>> getAppHistory(final Long id) {
    return ResponseEntity.ok(appService.getAppHistory(id));
  }
}
