package de.muenchen.oss.appdash.backend.application.exception;

import de.muenchen.oss.appdash.backend.openapi.model.ErrorResponse;
import io.micrometer.tracing.Span;
import io.micrometer.tracing.Tracer;
import jakarta.persistence.EntityNotFoundException;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

@Slf4j
@RestControllerAdvice
@RequiredArgsConstructor
public class GlobalExceptionHandler {
  private final ObjectProvider<Tracer> tracerProvider;

  // BAD REQUEST (400)
  @ExceptionHandler(BadRequestException.class)
  public ResponseEntity<ErrorResponse> handleBadRequest(final BadRequestException exception) {
    log.warn("Bad request: {}", exception.getMessage());
    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
        .body(buildErrorResponse(HttpStatus.BAD_REQUEST.name(), exception.getMessage(), null));
  }

  // FORBIDDEN (403)
  @ExceptionHandler({ForbiddenException.class, AccessDeniedException.class})
  public ResponseEntity<ErrorResponse> handleForbidden(final Exception exception) {
    log.warn("Access denied: {}", exception.getMessage());
    return ResponseEntity.status(HttpStatus.FORBIDDEN)
        .body(buildErrorResponse(HttpStatus.FORBIDDEN.name(), exception.getMessage(), null));
  }

  // NOT FOUND (404)
  @ExceptionHandler(EntityNotFoundException.class)
  public ResponseEntity<ErrorResponse> handleEntityNotFound(
      final EntityNotFoundException exception) {
    log.warn("Resource not found: {}", exception.getMessage());
    return ResponseEntity.status(HttpStatus.NOT_FOUND)
        .body(buildErrorResponse(HttpStatus.NOT_FOUND.name(), exception.getMessage(), null));
  }

  // CONFLICT (409)
  @ExceptionHandler(DuplicateResourceException.class)
  public ResponseEntity<ErrorResponse> handleDuplicateResource(
      final DuplicateResourceException exception) {
    log.warn("Resource conflict: {}", exception.getMessage());
    return ResponseEntity.status(HttpStatus.CONFLICT)
        .body(buildErrorResponse(HttpStatus.CONFLICT.name(), exception.getMessage(), null));
  }

  // SERVICE UNAVAILABLE (503)
  @ExceptionHandler(ExternalServiceException.class)
  public ResponseEntity<ErrorResponse> handleExternalServiceError(
      final ExternalServiceException exception) {
    log.error("External service failure: {}", exception.getMessage(), exception);
    return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
        .body(
            buildErrorResponse(
                HttpStatus.SERVICE_UNAVAILABLE.name(), exception.getMessage(), null));
  }

  // SPRING DTO VALIDATION FAILURES (400)
  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<ErrorResponse> handleValidationException(
      final MethodArgumentNotValidException exception) {
    final Map<String, Object> details = new HashMap<>();

    for (final FieldError error : exception.getBindingResult().getFieldErrors()) {
      final String field = error.getField();
      final String message = error.getDefaultMessage();

      details.compute(
          field,
          (k, v) -> {
            if (v == null) {
              final List<String> list = new ArrayList<>();
              list.add(message);
              return list;
            }
            if (v instanceof List<?> list) {
              @SuppressWarnings("unchecked")
              final List<String> strList = (List<String>) list;
              strList.add(message);
              return strList;
            }
            return v;
          });
    }

    log.warn("Validation failed for {} field(s)", details.size());
    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
        .body(
            buildErrorResponse(
                "VALIDATION_FAILED", "Validation failed for request payload", details));
  }

  // SPRING ResponseStatusException FALLBACK
  @ExceptionHandler(ResponseStatusException.class)
  public ResponseEntity<ErrorResponse> handleResponseStatusException(
      final ResponseStatusException exception) {
    log.warn("HTTP Exception [{}]: {}", exception.getStatusCode(), exception.getReason());
    return ResponseEntity.status(exception.getStatusCode())
        .body(
            buildErrorResponse(exception.getStatusCode().toString(), exception.getReason(), null));
  }

  // UNCAUGHT SYSTEM CRASHES (500)
  @ExceptionHandler(Exception.class)
  public ResponseEntity<ErrorResponse> handleGenericException(final Exception exception) {
    final String traceId = getOrGenerateTraceId();
    log.error("Unhandled server exception [Trace ID: {}]", traceId, exception);

    final ErrorResponse errorResponse =
        buildErrorResponse(
            HttpStatus.INTERNAL_SERVER_ERROR.name(),
            "An unexpected error occurred. Please contact support.",
            null,
            traceId);

    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
  }

  private ErrorResponse buildErrorResponse(
      final String error, final String message, final Map<String, Object> details) {
    return buildErrorResponse(error, message, details, getOrGenerateTraceId());
  }

  private ErrorResponse buildErrorResponse(
      final String error,
      final String message,
      final Map<String, Object> details,
      final String traceId) {
    final ErrorResponse response = new ErrorResponse();
    response.setError(error);
    response.setMessage(message);
    response.setDetails(details);
    response.setTimestamp(OffsetDateTime.now());
    response.setTraceId(traceId);
    return response;
  }

  private String getOrGenerateTraceId() {
    final Tracer tracer = tracerProvider.getIfAvailable();
    final Span currentSpan = tracer != null ? tracer.currentSpan() : null;
    final String traceId = currentSpan != null ? currentSpan.context().traceId() : null;
    return traceId != null ? traceId : UUID.randomUUID().toString();
  }
}
