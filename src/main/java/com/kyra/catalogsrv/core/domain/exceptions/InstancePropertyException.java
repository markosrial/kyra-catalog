package com.kyra.catalogsrv.core.domain.exceptions;

import lombok.Getter;

@Getter
public abstract class InstancePropertyException extends InstanceException {

  private final String property;

  protected InstancePropertyException(String name, String property, Object key) {
    super(name, key);
    this.property = property;
  }

}
