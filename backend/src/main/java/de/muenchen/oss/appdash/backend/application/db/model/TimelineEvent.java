package de.muenchen.oss.appdash.backend.application.db.model;

import de.muenchen.oss.appdash.backend.Constants;
import de.muenchen.oss.appdash.backend.common.BaseLongEntity;
import de.muenchen.oss.appdash.backend.openapi.model.Status;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.io.Serial;
import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

@Entity
@Table(
    name = "timeline_event",
    indexes = {
      @Index(
          name = "idx_timeline_event_process_start",
          columnList = "app_process_id, timestamp_start DESC")
    })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TimelineEvent extends BaseLongEntity {
  @Serial private static final long serialVersionUID = 1L;

  @Column(name = "timestamp_start", nullable = false)
  private Instant timestampStart;

  @Column(name = "timestamp_end")
  private Instant timestampEnd;

  @Enumerated(EnumType.STRING)
  @Column(name = "status", columnDefinition = Constants.COLUMN_TYPE_TEXT)
  private Status status;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "app_process_id", nullable = false)
  @OnDelete(action = OnDeleteAction.CASCADE)
  private AppProcess appProcess;
}
