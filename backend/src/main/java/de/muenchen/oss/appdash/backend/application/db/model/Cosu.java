package de.muenchen.oss.appdash.backend.application.db.model;

import de.muenchen.oss.appdash.backend.Constants;
import de.muenchen.oss.appdash.backend.common.BaseLongEntity;
import de.muenchen.oss.appdash.backend.openapi.model.NumberOfUsers;
import de.muenchen.oss.appdash.backend.openapi.model.OS;
import de.muenchen.oss.appdash.backend.openapi.model.Priority;
import de.muenchen.oss.appdash.backend.openapi.model.Status;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Index;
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
    name = "cosu",
    indexes = {@Index(name = "idx_cosu_name", columnList = "name")})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Cosu extends BaseLongEntity {
  @Serial private static final long serialVersionUID = 1L;

  @Column(name = "name", columnDefinition = Constants.COLUMN_TYPE_TEXT)
  private String name;

  @Column(name = "description", columnDefinition = Constants.COLUMN_TYPE_TEXT)
  private String description;

  @Column(name = "info_url", columnDefinition = Constants.COLUMN_TYPE_TEXT)
  private String infoUrl;

  @Column(name = "mdm", columnDefinition = Constants.COLUMN_TYPE_TEXT)
  private String mdm;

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

  @OneToMany(mappedBy = "cosu", cascade = CascadeType.ALL, orphanRemoval = true)
  @SQLRestriction(Constants.SQL_TYPE_COMMENT)
  @BatchSize(size = 50)
  @OrderBy(Constants.ORDER_BY_SORT_ORDER)
  private List<InfoMapping> commentInfos = new ArrayList<>();

  @OneToMany(mappedBy = "cosu", cascade = CascadeType.ALL, orphanRemoval = true)
  @SQLRestriction(Constants.SQL_TYPE_URL)
  @BatchSize(size = 50)
  @OrderBy(Constants.ORDER_BY_SORT_ORDER)
  private List<InfoMapping> urlInfos = new ArrayList<>();

  @OneToMany(mappedBy = "cosu", cascade = CascadeType.ALL, orphanRemoval = true)
  @SQLRestriction(Constants.SQL_TYPE_CLIENT)
  @BatchSize(size = 50)
  @OrderBy(Constants.ORDER_BY_SORT_ORDER)
  private List<InfoMapping> clientInfos = new ArrayList<>();

  @OneToMany(mappedBy = "cosu", cascade = CascadeType.ALL, orphanRemoval = true)
  @SQLRestriction(Constants.SQL_TYPE_ORIGIN)
  @BatchSize(size = 50)
  @OrderBy(Constants.ORDER_BY_SORT_ORDER)
  private List<InfoMapping> originInfos = new ArrayList<>();

  @ManyToMany(mappedBy = "cosus")
  private Set<App> apps = new HashSet<>();
}
