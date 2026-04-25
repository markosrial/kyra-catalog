package com.kyra.catalogsrv.core.domain.retrieval;

import com.kyra.catalogsrv.core.domain.common.SortingEnum;
import com.kyra.catalogsrv.infrastructure.repositories.elasticsearch.constants.BookDraftProps;

public enum BookDraftSort implements SortingEnum {

  TIMESTAMP(BookDraftProps.TIMESTAMP);

  private final String property;

  BookDraftSort(String property) {
    this.property = property;
  }

  @Override
  public String getPropertyName() {
    return property;
  }

}
