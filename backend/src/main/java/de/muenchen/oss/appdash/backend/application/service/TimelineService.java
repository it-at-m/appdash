package de.muenchen.oss.appdash.backend.application.service;

import de.muenchen.oss.appdash.backend.application.db.model.AppProcess;
import de.muenchen.oss.appdash.backend.application.db.model.TimelineEvent;
import de.muenchen.oss.appdash.backend.application.db.repository.TimelineEventRepository;
import de.muenchen.oss.appdash.backend.application.web.mapper.TimelineEventMapper;
import de.muenchen.oss.appdash.backend.openapi.model.Status;
import de.muenchen.oss.appdash.backend.openapi.model.TimelineEventDTO;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TimelineService {
  private final TimelineEventRepository timelineEventRepository;
  private final TimelineEventMapper timelineEventMapper;

  public List<TimelineEventDTO> getProcessTimeline(final Long processId) {
    return timelineEventMapper.toDtoList(
        timelineEventRepository.findByAppProcessIdOrderByTimestampStartDesc(processId));
  }

  public void recordInitialStatus(final AppProcess process) {
    syncStatusTimeline(process, null, process.getStatus());
  }

  public void syncStatusTimeline(
      final AppProcess process, final Status previousStatus, final Status newStatus) {
    if (Objects.equals(previousStatus, newStatus)) {
      return;
    }

    final Instant transitionTime = Instant.now();
    process.setTimestampStatusUpdated(transitionTime);

    if (previousStatus != null && process.getId() != null) {
      closeOpenEvents(process.getId(), transitionTime);
    }

    if (newStatus != null) {
      timelineEventRepository.save(new TimelineEvent(transitionTime, null, newStatus, process));
    }
  }

  private void closeOpenEvents(final Long processId, final Instant timestampEnd) {
    final List<TimelineEvent> openEvents =
        timelineEventRepository.findByAppProcessIdAndTimestampEndIsNull(processId);
    if (openEvents.isEmpty()) {
      return;
    }
    openEvents.forEach(event -> event.setTimestampEnd(timestampEnd));
    timelineEventRepository.saveAll(openEvents);
  }
}
