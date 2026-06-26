package com.kyra.catalogsrv.core.domain.retrieval;

import com.kyra.catalogsrv.core.domain.common.SortingEnum;
import com.kyra.catalogsrv.core.domain.retrieval.constants.RetrievalTaskProps;

public enum RetrievalTaskSort implements SortingEnum {

  CREATED_AT(RetrievalTaskProps.CREATED_AT);

  private final String property;

  RetrievalTaskSort(String property) {
    this.property = property;
  }

  @Override
  public String getPropertyName() {
    return property;
  }

}
