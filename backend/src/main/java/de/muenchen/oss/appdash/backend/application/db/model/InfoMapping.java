package de.muenchen.oss.appdash.backend.application.db.model;

import de.muenchen.oss.appdash.backend.Constants;
import de.muenchen.oss.appdash.backend.common.BaseLongEntity;
import de.muenchen.oss.appdash.backend.openapi.model.InfoType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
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
@Table(name = "info_mapping")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class InfoMapping extends BaseLongEntity {
  @Serial private static final long serialVersionUID = 1L;

  @Enumerated(EnumType.STRING)
  @Column(
      name = Constants.COLUMN_INFO_TYPE,
      nullable = false,
      columnDefinition = Constants.COLUMN_TYPE_TEXT)
  private InfoType type;

  @Column(name = "mapping_key", nullable = false, columnDefinition = Constants.COLUMN_TYPE_TEXT)
  private String key;

  @Column(name = "mapping_value", columnDefinition = Constants.COLUMN_TYPE_TEXT)
  private String value;

  @Column(name = "sort_order", nullable = false)
  private int sortOrder;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "app_id")
  @OnDelete(action = OnDeleteAction.CASCADE)
  private App app;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "app_process_id")
  @OnDelete(action = OnDeleteAction.CASCADE)
  private AppProcess appProcess;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "cosu_id")
  @OnDelete(action = OnDeleteAction.CASCADE)
  private Cosu cosu;
}
