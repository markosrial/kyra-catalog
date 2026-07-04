package com.kyra.catalogsrv.core.domain.exceptions;

import lombok.Getter;

@Getter
public class UnmodifiableInstancePropertyException extends InstancePropertyException {

  private final Object newKey;

  public UnmodifiableInstancePropertyException(String name, String property, Object key, Object newKey) {
    super(name, property, key);
    this.newKey = newKey;
  }
}
