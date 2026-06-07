package com.kyra.catalogsrv.presentation.rest.dtos.common;

import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PageResultDto<T> {

  List<T> items;

  int pageNumber;

  int pageSize;

  long totalElements;

  int totalPages;

}
