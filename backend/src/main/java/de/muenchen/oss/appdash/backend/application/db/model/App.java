package de.muenchen.oss.appdash.backend.application.db.model;

import de.muenchen.oss.appdash.backend.Constants;
import de.muenchen.oss.appdash.backend.common.BaseLongEntity;
import de.muenchen.oss.appdash.backend.openapi.model.Category;
import de.muenchen.oss.appdash.backend.openapi.model.Mbuc;
import de.muenchen.oss.appdash.backend.openapi.model.Priority;
import de.muenchen.oss.appdash.backend.openapi.model.Visibility;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import java.io.Serial;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.BatchSize;
import org.hibernate.annotations.SQLRestriction;

@Entity
@Table(
    name = "app",
    indexes = {
      @Index(name = "idx_app_visibility_name", columnList = "visibility, name"),
      @Index(name = "idx_app_name", columnList = "name"),
      @Index(name = "idx_app_timestamp_created_desc", columnList = "timestamp_created DESC"),
      @Index(name = "idx_app_timestamp_updated_desc", columnList = "timestamp_updated DESC")
    })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class App extends BaseLongEntity {
  @Serial private static final long serialVersionUID = 1L;

  @Column(name = "name", columnDefinition = Constants.COLUMN_TYPE_TEXT)
  private String name;

  @Column(name = "creator", columnDefinition = Constants.COLUMN_TYPE_TEXT)
  private String creator;

  @Column(name = "img", columnDefinition = Constants.COLUMN_TYPE_TEXT)
  private String img;

  @Column(name = "description", columnDefinition = Constants.COLUMN_TYPE_TEXT)
  private String description;

  @Column(name = "bundle_id", columnDefinition = Constants.COLUMN_TYPE_TEXT)
  private String bundleId;

  @Column(name = "appstore_id", columnDefinition = Constants.COLUMN_TYPE_TEXT)
  private String appstoreId;

  @Column(name = "epic_key", columnDefinition = Constants.COLUMN_TYPE_TEXT)
  private String epicKey;

  @Column(name = "privacy_policy", columnDefinition = Constants.COLUMN_TYPE_TEXT)
  private String privacyPolicy;

  @Column(name = "website", columnDefinition = Constants.COLUMN_TYPE_TEXT)
  private String website;

  @Column(name = "is_internal")
  private Boolean isInternal;

  @Enumerated(EnumType.STRING)
  @Column(name = "priority", columnDefinition = Constants.COLUMN_TYPE_TEXT)
  private Priority priority;

  @Enumerated(EnumType.STRING)
  @Column(name = "category", columnDefinition = Constants.COLUMN_TYPE_TEXT)
  private Category category;

  @Enumerated(EnumType.STRING)
  @Column(name = "mbuc", columnDefinition = Constants.COLUMN_TYPE_TEXT)
  private Mbuc mbuc;

  @Enumerated(EnumType.STRING)
  @Column(name = "visibility", columnDefinition = Constants.COLUMN_TYPE_TEXT)
  private Visibility visibility;

  @OneToMany(mappedBy = "app", cascade = CascadeType.ALL, orphanRemoval = true)
  @SQLRestriction(Constants.SQL_TYPE_CUSTOMER)
  @BatchSize(size = 50)
  @OrderBy(Constants.ORDER_BY_SORT_ORDER)
  private List<InfoMapping> customerInfos = new ArrayList<>();

  @OneToMany(mappedBy = "app", cascade = CascadeType.ALL, orphanRemoval = true)
  @SQLRestriction(Constants.SQL_TYPE_URL)
  @BatchSize(size = 50)
  @OrderBy(Constants.ORDER_BY_SORT_ORDER)
  private List<InfoMapping> urlInfos = new ArrayList<>();

  @OneToMany(mappedBy = "app", cascade = CascadeType.ALL, orphanRemoval = true)
  @SQLRestriction(Constants.SQL_TYPE_IMG)
  @BatchSize(size = 50)
  @OrderBy(Constants.ORDER_BY_SORT_ORDER)
  private List<InfoMapping> imgInfos = new ArrayList<>();

  @OneToMany(mappedBy = "app", cascade = CascadeType.ALL, orphanRemoval = true)
  @SQLRestriction(Constants.SQL_TYPE_PRIVACY)
  @BatchSize(size = 50)
  @OrderBy(Constants.ORDER_BY_SORT_ORDER)
  private List<InfoMapping> privacyInfos = new ArrayList<>();

  @ManyToMany
  @JoinTable(
      name = "cosu_assignment",
      joinColumns = @JoinColumn(name = "app_id"),
      inverseJoinColumns = @JoinColumn(name = "cosu_id"))
  private Set<Cosu> cosus = new HashSet<>();

  @ManyToMany
  @JoinTable(
      name = "app_group_assignment",
      joinColumns = @JoinColumn(name = "app_id"),
      inverseJoinColumns = @JoinColumn(name = "app_group_id"))
  private Set<AppGroup> appGroups = new HashSet<>();

  @OneToMany(mappedBy = "app", cascade = CascadeType.ALL, orphanRemoval = true)
  private Set<AppProcess> appProcesses = new HashSet<>();
}
