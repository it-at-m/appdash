package de.muenchen.oss.appdash.backend.application.db.model;

import de.muenchen.oss.appdash.backend.Constants;
import de.muenchen.oss.appdash.backend.common.BaseLongEntity;
import de.muenchen.oss.appdash.backend.openapi.model.FileType;
import de.muenchen.oss.appdash.backend.openapi.model.Provider;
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
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

@Entity
@Table(
    name = "scan",
    indexes = {
      @Index(
          name = "idx_scan_process_created",
          columnList = "app_process_id, timestamp_created DESC")
    })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Scan extends BaseLongEntity {
  @Serial private static final long serialVersionUID = 1L;

  @Column(name = "scan_key", columnDefinition = Constants.COLUMN_TYPE_TEXT)
  private String scanKey;

  @Column(name = "size", columnDefinition = Constants.COLUMN_TYPE_TEXT)
  private String size;

  @Column(name = "version", columnDefinition = Constants.COLUMN_TYPE_TEXT)
  private String version;

  @Column(name = "score")
  private Integer score;

  @Column(name = "cnt_files")
  private Integer cntFiles;

  @Enumerated(EnumType.STRING)
  @Column(name = "file_type", columnDefinition = Constants.COLUMN_TYPE_TEXT)
  private FileType fileType;

  @Enumerated(EnumType.STRING)
  @Column(name = "provider", columnDefinition = Constants.COLUMN_TYPE_TEXT)
  private Provider provider;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "app_process_id")
  @OnDelete(action = OnDeleteAction.CASCADE)
  private AppProcess appProcess;
}
