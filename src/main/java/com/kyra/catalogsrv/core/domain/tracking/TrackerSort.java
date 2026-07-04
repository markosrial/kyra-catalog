package com.kyra.catalogsrv.core.domain.tracking;

import com.kyra.catalogsrv.core.domain.common.SortingEnum;
import com.kyra.catalogsrv.core.domain.tracking.constants.TrackerProps;

public enum TrackerSort implements SortingEnum {

  LAST_MODIFICATION(TrackerProps.MODIFIED);

  private final String property;

  TrackerSort(String property) {
    this.property = property;
  }

  @Override
  public String getPropertyName() {
    return property;
  }

}
