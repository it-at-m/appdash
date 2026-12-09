package de.muenchen.oss.appdash.backend.application.web.delegate;

import de.muenchen.oss.appdash.backend.application.service.ProcessService;
import de.muenchen.oss.appdash.backend.openapi.api.ProcessesApiDelegate;
import de.muenchen.oss.appdash.backend.openapi.model.AppProcessDetailDTO;
import de.muenchen.oss.appdash.backend.openapi.model.TimelineEventDTO;
import de.muenchen.oss.appdash.backend.security.Authorities;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@PreAuthorize(Authorities.USER)
public class ProcessDelegateImpl implements ProcessesApiDelegate {
  private final ProcessService processService;

  @Override
  @PreAuthorize(Authorities.ADMIN)
  public ResponseEntity<AppProcessDetailDTO> createAppProcess(
      final Long appId, final AppProcessDetailDTO appProcessDetailDTO) {
    final AppProcessDetailDTO response = processService.createProcess(appId, appProcessDetailDTO);
    return ResponseEntity.status(HttpStatus.CREATED).body(response);
  }

  @Override
  @PreAuthorize(Authorities.ADMIN)
  public ResponseEntity<AppProcessDetailDTO> updateAppProcess(
      final Long appId, final Long processId, final AppProcessDetailDTO appProcessDetailDTO) {
    return ResponseEntity.ok(processService.updateProcess(appId, processId, appProcessDetailDTO));
  }

  @Override
  @PreAuthorize(Authorities.ADMIN)
  public ResponseEntity<Void> deleteAppProcess(final Long appId, final Long processId) {
    processService.deleteProcess(appId, processId);
    return ResponseEntity.noContent().build();
  }

  @Override
  @PreAuthorize(Authorities.BETRIEB)
  public ResponseEntity<List<TimelineEventDTO>> getAppProcessTimeline(
      final Long appId, final Long processId) {
    return ResponseEntity.ok(processService.getProcessTimeline(appId, processId));
  }
}
