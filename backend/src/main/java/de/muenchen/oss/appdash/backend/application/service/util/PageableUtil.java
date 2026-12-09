package de.muenchen.oss.appdash.backend.application.service.util;

import de.muenchen.oss.appdash.backend.application.exception.BadRequestException;
import de.muenchen.oss.appdash.backend.common.BaseLongEntity_;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.util.StringUtils;

public final class PageableUtil {
  private static final int DEFAULT_PAGE = 0;
  private static final int DEFAULT_SIZE = 20;
  private static final int MAX_SIZE = 100;

  private PageableUtil() {}

  public static Pageable toPageable(
      final Integer page,
      final Integer size,
      final String sort,
      final String defaultField,
      final Set<String> allowedSortFields) {
    final int pageIndex = (page != null && page >= 0) ? page : DEFAULT_PAGE;
    final int pageSize = (size != null && size > 0) ? Math.min(size, MAX_SIZE) : DEFAULT_SIZE;

    Sort sorting = parseSort(sort, defaultField, allowedSortFields);
    if (sorting.getOrderFor(BaseLongEntity_.ID) == null) {
      sorting = sorting.and(Sort.by(Sort.Direction.ASC, BaseLongEntity_.ID));
    }

    return PageRequest.of(pageIndex, pageSize, sorting);
  }

  public static Pageable toPageable(
      final Integer page,
      final Integer size,
      final String defaultField,
      final Sort.Direction direction) {
    final int pageIndex = (page != null && page >= 0) ? page : DEFAULT_PAGE;
    final int pageSize = (size != null && size > 0) ? Math.min(size, MAX_SIZE) : DEFAULT_SIZE;

    Sort sorting = Sort.by(direction, defaultField);
    if (!BaseLongEntity_.ID.equalsIgnoreCase(defaultField)) {
      sorting = sorting.and(Sort.by(Sort.Direction.ASC, BaseLongEntity_.ID));
    }

    return PageRequest.of(pageIndex, pageSize, sorting);
  }

  private static Sort parseSort(
      final String sort, final String defaultField, final Set<String> allowedSortFields) {
    if (!StringUtils.hasText(sort)) {
      return Sort.by(Sort.Direction.ASC, defaultField);
    }
    final String[] parts = sort.split(",");
    final String property = parts[0].trim();
    if (allowedSortFields != null && !allowedSortFields.contains(property)) {
      throw new BadRequestException("Invalid sort property: " + property);
    }
    final Sort.Direction direction =
        (parts.length > 1 && Sort.Direction.DESC.name().equalsIgnoreCase(parts[1].trim()))
            ? Sort.Direction.DESC
            : Sort.Direction.ASC;

    return Sort.by(direction, property);
  }

  public static <E, D, P> P toPageDto(
      final Page<E> page, final Function<E, D> mapper, final PageConstructor<D, P> constructor) {
    return constructor.create(
        page.getTotalElements(),
        page.getTotalPages(),
        page.getNumber(),
        page.getSize(),
        page.getContent().stream().map(mapper).toList());
  }

  @FunctionalInterface
  public interface PageConstructor<D, P> {
    P create(long totalElements, int totalPages, int pageNumber, int pageSize, List<D> content);
  }
}
