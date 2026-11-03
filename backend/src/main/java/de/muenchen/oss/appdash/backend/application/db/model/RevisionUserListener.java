package de.muenchen.oss.appdash.backend.application.db.model;

import org.hibernate.envers.RevisionListener;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;

public class RevisionUserListener implements RevisionListener {
  @Override
  public void newRevision(final Object revisionEntity) {
    final RevisionUser rev = (RevisionUser) revisionEntity;
    final Authentication auth = SecurityContextHolder.getContext().getAuthentication();

    if (auth != null && auth.isAuthenticated()) {
      String username = null;

      if (auth.getPrincipal() instanceof Jwt jwt) {
        username = jwt.getClaimAsString("preferred_username");
        if (username == null || username.isBlank()) {
          username = jwt.getClaimAsString("username");
        }
        if (username == null || username.isBlank()) {
          username = jwt.getClaimAsString("name");
        }
      }

      if (username == null || username.isBlank()) {
        username = auth.getName();
      }

      rev.setUsername(username);
    } else {
      rev.setUsername("system");
    }
  }
}
