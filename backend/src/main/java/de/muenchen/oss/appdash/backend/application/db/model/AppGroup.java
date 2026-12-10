package de.muenchen.oss.appdash.backend.application.db.model;

import de.muenchen.oss.appdash.backend.Constants;
import de.muenchen.oss.appdash.backend.common.BaseLongEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Index;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import java.io.Serial;
import java.util.HashSet;
import java.util.Set;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(
    name = "app_group",
    indexes = {@Index(name = "idx_app_group_mail", columnList = "mail")})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AppGroup extends BaseLongEntity {
  @Serial private static final long serialVersionUID = 1L;

  @Column(name = "mail", length = 254, nullable = false)
  private String mail;

  @Column(name = "color", length = 7, nullable = false)
  private String color = Constants.DEFAULT_COLOR;

  @Column(name = "setting_control_interval", nullable = false)
  private Integer settingControlInterval = 3;

  @Column(name = "setting_mail_report", nullable = false)
  private Boolean settingMailReport = false;

  @Column(name = "setting_mail_scan_error", nullable = false)
  private Boolean settingMailScanError = false;

  @Column(name = "setting_mail_scan_degraded", nullable = false)
  private Boolean settingMailScanDegraded = false;

  @Column(name = "setting_mail_scan_success", nullable = false)
  private Boolean settingMailScanSuccess = false;

  @Column(name = "setting_mail_app_removed", nullable = false)
  private Boolean settingMailAppRemoved = false;

  @ManyToMany(mappedBy = "appGroups")
  private Set<App> apps = new HashSet<>();
}
