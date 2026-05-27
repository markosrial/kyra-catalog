package com.kyra.catalogsrv.core.domain.common;

import java.util.List;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.domain.Page;

@Getter
@Setter
@Builder
public class PageResult<T> {

  List<T> items;

  int pageNumber;

  int pageSize;

  long totalElements;

  int totalPages;

  public static <T> PageResult<T> fromPage(Page<T> page) {
    return PageResult.<T>builder()
        .items(page.getContent())
        .pageNumber(page.getNumber())
        .pageSize(page.getSize())
        .totalElements(page.getTotalElements())
        .totalPages(page.getTotalPages())
        .build();
  }

}
