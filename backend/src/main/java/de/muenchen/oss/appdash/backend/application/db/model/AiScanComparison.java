package de.muenchen.oss.appdash.backend.application.db.model;

import de.muenchen.oss.appdash.backend.Constants;
import de.muenchen.oss.appdash.backend.common.BaseLongEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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

@Entity
@Table(
    name = "ai_scan_comparison",
    indexes = {
      @Index(name = "idx_ai_scan_comp_scan_one", columnList = "scan_one_id"),
      @Index(name = "idx_ai_scan_comp_scan_two", columnList = "scan_two_id")
    })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AiScanComparison extends BaseLongEntity {
  @Serial private static final long serialVersionUID = 1L;

  @Column(name = "libraries", columnDefinition = Constants.COLUMN_TYPE_TEXT)
  private String libraries;

  @Column(name = "permissions", columnDefinition = Constants.COLUMN_TYPE_TEXT)
  private String permissions;

  @Column(name = "domains", columnDefinition = Constants.COLUMN_TYPE_TEXT)
  private String domains;

  @Column(name = "general", columnDefinition = Constants.COLUMN_TYPE_TEXT)
  private String general;

  @Column(name = "summary", columnDefinition = Constants.COLUMN_TYPE_TEXT)
  private String summary;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "scan_one_id", nullable = false)
  private Scan scanOne;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "scan_two_id", nullable = false)
  private Scan scanTwo;
}
