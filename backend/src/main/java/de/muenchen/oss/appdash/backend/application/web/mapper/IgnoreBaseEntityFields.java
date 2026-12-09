package de.muenchen.oss.appdash.backend.application.web.mapper;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import org.mapstruct.Mapping;

@Retention(RetentionPolicy.CLASS)
@Mapping(target = "id", ignore = true)
@Mapping(target = "timestampCreated", ignore = true)
@Mapping(target = "timestampUpdated", ignore = true)
public @interface IgnoreBaseEntityFields {}
