package de.muenchen.oss.appdash.backend.application.db.model;

import de.muenchen.oss.appdash.backend.Constants;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@ToString
public class InfoMapping implements Serializable {
  private static final long serialVersionUID = 1L;

  @Column(name = "mapping_key", nullable = false)
  private String key;

  @Column(name = "mapping_value", columnDefinition = Constants.COLUMN_TYPE_TEXT)
  private String value;
}
