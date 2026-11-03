package de.muenchen.oss.appdash.backend.application.db.model;

import de.muenchen.oss.appdash.backend.Constants;
import de.muenchen.oss.appdash.backend.common.BaseLongEntity;
import de.muenchen.oss.appdash.backend.openapi.model.NumberOfUsers;
import de.muenchen.oss.appdash.backend.openapi.model.OS;
import de.muenchen.oss.appdash.backend.openapi.model.ProtectionLevel;
import de.muenchen.oss.appdash.backend.openapi.model.Status;
import de.muenchen.oss.appdash.backend.openapi.model.Trend;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.envers.Audited;
import org.hibernate.envers.NotAudited;

@Entity
@Table(name = "app_process")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Audited
public class AppProcess extends BaseLongEntity {
  private static final long serialVersionUID = 1L;

  @CreationTimestamp
  @Column(name = "timestamp_created")
  @NotAudited
  private Instant timestampCreated;

  @UpdateTimestamp
  @Column(name = "timestamp_updated")
  @NotAudited
  private Instant timestampUpdated;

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

  @ManyToOne
  @JoinColumn(name = "app_id")
  @OnDelete(action = OnDeleteAction.CASCADE)
  private App app;

  @ElementCollection
  @CollectionTable(
      name = "app_process_customer_info",
      joinColumns = @JoinColumn(name = "app_process_id"))
  @OrderColumn(name = "sort_order")
  private List<InfoMapping> customerInfos = new ArrayList<>();

  @ElementCollection
  @CollectionTable(
      name = "app_process_url_info",
      joinColumns = @JoinColumn(name = "app_process_id"))
  @OrderColumn(name = "sort_order")
  private List<InfoMapping> urlInfos = new ArrayList<>();

  @ElementCollection
  @CollectionTable(
      name = "app_process_rsm_key_info",
      joinColumns = @JoinColumn(name = "app_process_id"))
  @OrderColumn(name = "sort_order")
  private List<InfoMapping> rsmKeyInfos = new ArrayList<>();

  @ElementCollection
  @CollectionTable(
      name = "app_process_comment_info",
      joinColumns = @JoinColumn(name = "app_process_id"))
  @OrderColumn(name = "sort_order")
  private List<InfoMapping> commentInfos = new ArrayList<>();

  @ElementCollection
  @CollectionTable(
      name = "app_process_license_info",
      joinColumns = @JoinColumn(name = "app_process_id"))
  @OrderColumn(name = "sort_order")
  private List<InfoMapping> licenseInfos = new ArrayList<>();

  @ElementCollection
  @CollectionTable(
      name = "app_process_cloud_info",
      joinColumns = @JoinColumn(name = "app_process_id"))
  @OrderColumn(name = "sort_order")
  private List<InfoMapping> cloudInfos = new ArrayList<>();

  @ElementCollection
  @CollectionTable(
      name = "app_process_client_info",
      joinColumns = @JoinColumn(name = "app_process_id"))
  @OrderColumn(name = "sort_order")
  private List<InfoMapping> clientInfos = new ArrayList<>();

  @ElementCollection
  @CollectionTable(
      name = "app_process_origin_info",
      joinColumns = @JoinColumn(name = "app_process_id"))
  @OrderColumn(name = "sort_order")
  private List<InfoMapping> originInfos = new ArrayList<>();
}
