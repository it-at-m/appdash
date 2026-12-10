package de.muenchen.oss.appdash.backend.application.db.model;

import de.muenchen.oss.appdash.backend.Constants;
import de.muenchen.oss.appdash.backend.common.BaseLongEntity;
import de.muenchen.oss.appdash.backend.openapi.model.NumberOfUsers;
import de.muenchen.oss.appdash.backend.openapi.model.OS;
import de.muenchen.oss.appdash.backend.openapi.model.ProtectionLevel;
import de.muenchen.oss.appdash.backend.openapi.model.Status;
import de.muenchen.oss.appdash.backend.openapi.model.Trend;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import java.io.Serial;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.BatchSize;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import org.hibernate.annotations.SQLRestriction;

@Entity
@Table(
    name = "app_process",
    indexes = {@Index(name = "idx_app_process_app_filter_cover", columnList = "app_id")})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AppProcess extends BaseLongEntity {
  @Serial private static final long serialVersionUID = 1L;

  @Column(name = "timestamp_status_updated")
  private Instant timestampStatusUpdated;

  @Column(name = "timestamp_store_updated")
  private Instant timestampStoreUpdated;

  @Column(name = "timestamp_focus")
  private Instant timestampFocus;

  @Column(name = "timestamp_control_updated")
  private Instant timestampControlUpdated;

  @Column(name = "description", columnDefinition = Constants.COLUMN_TYPE_TEXT)
  private String description;

  @Column(name = "mdm", columnDefinition = Constants.COLUMN_TYPE_TEXT)
  private String mdm;

  @Column(name = "is_pilot")
  private Boolean isPilot;

  @Column(name = "is_critical")
  private Boolean isCritical;

  @Enumerated(EnumType.STRING)
  @Column(name = "os", columnDefinition = Constants.COLUMN_TYPE_TEXT)
  private OS os;

  @Enumerated(EnumType.STRING)
  @Column(name = "trend", columnDefinition = Constants.COLUMN_TYPE_TEXT)
  private Trend trend;

  @Enumerated(EnumType.STRING)
  @Column(name = "number_of_users", columnDefinition = Constants.COLUMN_TYPE_TEXT)
  private NumberOfUsers numberOfUsers;

  @Enumerated(EnumType.STRING)
  @Column(name = "status", columnDefinition = Constants.COLUMN_TYPE_TEXT)
  private Status status;

  @Enumerated(EnumType.STRING)
  @Column(name = "confidentiality", columnDefinition = Constants.COLUMN_TYPE_TEXT)
  private ProtectionLevel confidentiality;

  @Enumerated(EnumType.STRING)
  @Column(name = "integrity", columnDefinition = Constants.COLUMN_TYPE_TEXT)
  private ProtectionLevel integrity;

  @Enumerated(EnumType.STRING)
  @Column(name = "availability", columnDefinition = Constants.COLUMN_TYPE_TEXT)
  private ProtectionLevel availability;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "app_id")
  @OnDelete(action = OnDeleteAction.CASCADE)
  private App app;

  @OneToMany(mappedBy = "appProcess", cascade = CascadeType.ALL, orphanRemoval = true)
  @SQLRestriction(Constants.SQL_TYPE_CUSTOMER)
  @BatchSize(size = 50)
  @OrderBy(Constants.ORDER_BY_SORT_ORDER)
  private List<InfoMapping> customerInfos = new ArrayList<>();

  @OneToMany(mappedBy = "appProcess", cascade = CascadeType.ALL, orphanRemoval = true)
  @SQLRestriction(Constants.SQL_TYPE_URL)
  @BatchSize(size = 50)
  @OrderBy(Constants.ORDER_BY_SORT_ORDER)
  private List<InfoMapping> urlInfos = new ArrayList<>();

  @OneToMany(mappedBy = "appProcess", cascade = CascadeType.ALL, orphanRemoval = true)
  @SQLRestriction(Constants.SQL_TYPE_RSM_KEY)
  @BatchSize(size = 50)
  @OrderBy(Constants.ORDER_BY_SORT_ORDER)
  private List<InfoMapping> rsmKeyInfos = new ArrayList<>();

  @OneToMany(mappedBy = "appProcess", cascade = CascadeType.ALL, orphanRemoval = true)
  @SQLRestriction(Constants.SQL_TYPE_COMMENT)
  @BatchSize(size = 50)
  @OrderBy(Constants.ORDER_BY_SORT_ORDER)
  private List<InfoMapping> commentInfos = new ArrayList<>();

  @OneToMany(mappedBy = "appProcess", cascade = CascadeType.ALL, orphanRemoval = true)
  @SQLRestriction(Constants.SQL_TYPE_LICENSE)
  @BatchSize(size = 50)
  @OrderBy(Constants.ORDER_BY_SORT_ORDER)
  private List<InfoMapping> licenseInfos = new ArrayList<>();

  @OneToMany(mappedBy = "appProcess", cascade = CascadeType.ALL, orphanRemoval = true)
  @SQLRestriction(Constants.SQL_TYPE_CLOUD)
  @BatchSize(size = 50)
  @OrderBy(Constants.ORDER_BY_SORT_ORDER)
  private List<InfoMapping> cloudInfos = new ArrayList<>();

  @OneToMany(mappedBy = "appProcess", cascade = CascadeType.ALL, orphanRemoval = true)
  @SQLRestriction(Constants.SQL_TYPE_AI)
  @BatchSize(size = 50)
  @OrderBy(Constants.ORDER_BY_SORT_ORDER)
  private List<InfoMapping> aiInfos = new ArrayList<>();

  @OneToMany(mappedBy = "appProcess", cascade = CascadeType.ALL, orphanRemoval = true)
  @SQLRestriction(Constants.SQL_TYPE_CLIENT)
  @BatchSize(size = 50)
  @OrderBy(Constants.ORDER_BY_SORT_ORDER)
  private List<InfoMapping> clientInfos = new ArrayList<>();

  @OneToMany(mappedBy = "appProcess", cascade = CascadeType.ALL, orphanRemoval = true)
  @SQLRestriction(Constants.SQL_TYPE_ORIGIN)
  @BatchSize(size = 50)
  @OrderBy(Constants.ORDER_BY_SORT_ORDER)
  private List<InfoMapping> originInfos = new ArrayList<>();
}
