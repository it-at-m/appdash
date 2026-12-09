package de.muenchen.oss.appdash.backend.application.service.connector.mail;

import de.muenchen.oss.appdash.backend.application.db.model.App;
import de.muenchen.oss.appdash.backend.openapi.model.OS;
import de.muenchen.oss.appdash.backend.openapi.model.Trend;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAccessor;
import java.util.Date;
import java.util.Locale;
import org.springframework.stereotype.Component;

@Component("mailFormatter")
public class MailFormatter {
  private static final DateTimeFormatter STANDARD_DATE =
      DateTimeFormatter.ofPattern("dd.MM.yyyy", Locale.GERMANY);

  public String getScoreCssClass(final Integer score) {
    if (score == null) return "border-blue";
    if (score > 60) return "border-green-3";
    if (score > 55) return "border-green-2";
    if (score > 50) return "border-green-1";
    if (score > 45) return "border-red-1";
    if (score > 40) return "border-red-2";
    if (score > 0) return "border-red-3";
    return "border-blue";
  }

  public String getTrendIcon(final Trend trend) {
    if (trend == null) {
      return "🆕";
    }
    return switch (trend) {
      case RISING -> "🟢 ⬆";
      case FALLING -> "🔴 ⬇";
      case STABLE -> "⚪ ➡";
    };
  }

  public String getOsClass(final OS os) {
    return os == OS.ANDROID ? "os-android" : "os-ios";
  }

  public String formatDate(final Object dateObj) {
    if (dateObj == null) {
      return "-";
    }
    if (dateObj instanceof Date date) {
      return STANDARD_DATE.format(date.toInstant().atZone(ZoneId.systemDefault()));
    }
    if (dateObj instanceof Instant instant) {
      return STANDARD_DATE.format(instant.atZone(ZoneId.systemDefault()));
    }
    if (dateObj instanceof TemporalAccessor temporalAccessor) {
      return STANDARD_DATE.format(temporalAccessor);
    }
    return dateObj.toString();
  }

  public String getBundleOrAppstoreId(final App app) {
    if (app == null) return "-";
    return app.getBundleId() != null && !app.getBundleId().isBlank()
        ? app.getBundleId()
        : app.getAppstoreId() != null ? app.getAppstoreId() : "-";
  }
}
