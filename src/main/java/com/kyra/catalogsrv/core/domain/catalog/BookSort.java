package com.kyra.catalogsrv.core.domain.catalog;

import com.kyra.catalogsrv.core.domain.common.SortingEnum;
import com.kyra.catalogsrv.infrastructure.repositories.elasticsearch.constants.BookProps;

public enum BookSort implements SortingEnum {

  PUBLISH_DATE(BookProps.PUBLISHED),
  TITLE(BookProps.TITLE);

  private final String property;

  BookSort(String property) {
    this.property = property;
  }

  @Override
  public String getPropertyName() {
    return property;
  }
}
