package de.muenchen.oss.appdash.backend.application.db.model;

import de.muenchen.oss.appdash.backend.Constants;
import de.muenchen.oss.appdash.backend.common.BaseLongEntity;
import de.muenchen.oss.appdash.backend.openapi.model.NumberOfUsers;
import de.muenchen.oss.appdash.backend.openapi.model.OS;
import de.muenchen.oss.appdash.backend.openapi.model.Priority;
import de.muenchen.oss.appdash.backend.openapi.model.Status;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.envers.Audited;
import org.hibernate.envers.NotAudited;

@Entity
@Table(name = "cosu")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Audited
public class Cosu extends BaseLongEntity {
  private static final long serialVersionUID = 1L;

  @CreationTimestamp
  @Column(name = "timestamp_created")
  @NotAudited
  private Instant timestampCreated;

  @UpdateTimestamp
  @Column(name = "timestamp_updated")
  @NotAudited
  private Instant timestampUpdated;

  @Column(name = "name", columnDefinition = Constants.COLUMN_TYPE_TEXT)
  private String name;

  @Column(name = "description", columnDefinition = Constants.COLUMN_TYPE_TEXT)
  private String description;

  @Column(name = "info_url", columnDefinition = Constants.COLUMN_TYPE_TEXT)
  private String infoUrl;

  @Column(name = "mdm", columnDefinition = Constants.COLUMN_TYPE_TEXT)
  private String mdm;

  @Column(name = "e_key", columnDefinition = Constants.COLUMN_TYPE_TEXT)
  private String eKey;

  @Column(name = "epic_key", columnDefinition = Constants.COLUMN_TYPE_TEXT)
  private String epicKey;

  @Enumerated(EnumType.STRING)
  @Column(name = "number_of_users", columnDefinition = Constants.COLUMN_TYPE_TEXT)
  private NumberOfUsers numberOfUsers;

  @Enumerated(EnumType.STRING)
  @Column(name = "priority", columnDefinition = Constants.COLUMN_TYPE_TEXT)
  private Priority priority;

  @Enumerated(EnumType.STRING)
  @Column(name = "os", columnDefinition = Constants.COLUMN_TYPE_TEXT)
  private OS os;

  @Enumerated(EnumType.STRING)
  @Column(name = "status", columnDefinition = Constants.COLUMN_TYPE_TEXT)
  private Status status;

  @ElementCollection
  @CollectionTable(name = "cosu_comment_info", joinColumns = @JoinColumn(name = "cosu_id"))
  @OrderColumn(name = "sort_order")
  private List<InfoMapping> commentInfos = new ArrayList<>();

  @ElementCollection
  @CollectionTable(name = "cosu_url_info", joinColumns = @JoinColumn(name = "cosu_id"))
  @OrderColumn(name = "sort_order")
  private List<InfoMapping> urlInfos = new ArrayList<>();

  @ElementCollection
  @CollectionTable(name = "cosu_client_info", joinColumns = @JoinColumn(name = "cosu_id"))
  @OrderColumn(name = "sort_order")
  private List<InfoMapping> clientInfos = new ArrayList<>();

  @ElementCollection
  @CollectionTable(name = "cosu_origin_info", joinColumns = @JoinColumn(name = "cosu_id"))
  @OrderColumn(name = "sort_order")
  private List<InfoMapping> originInfos = new ArrayList<>();

  @ManyToMany
  @JoinTable(
      name = "cosu_assignment",
      joinColumns = @JoinColumn(name = "cosu_id"),
      inverseJoinColumns = @JoinColumn(name = "app_id"))
  private Set<App> apps = new HashSet<>();
}
