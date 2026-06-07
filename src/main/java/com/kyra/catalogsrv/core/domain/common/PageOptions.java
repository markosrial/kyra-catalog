package com.kyra.catalogsrv.core.domain.common;

import static org.springframework.data.domain.Sort.Direction;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.domain.PageRequest;

/**
 * Proxy class for Pageable, with page and sorting details. Uses the {{@link SortingEnum}} interface
 * to determine the sort property
 *
 * @param <T> the sorting type
 */
@Getter
@Setter
@AllArgsConstructor
@Builder
public class PageOptions<T extends SortingEnum> {

  private int page;

  private int size;

  private T sortProperty;

  private Direction sortDirection;

  public PageRequest toPageable() {

    PageRequest p = PageRequest.of(page, size);
    if (sortProperty != null) {
      p = p.withSort(sortDirection, sortProperty.getPropertyName());
    }

    return p;

  }

}
