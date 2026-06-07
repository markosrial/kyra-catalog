package com.kyra.catalogsrv.core.domain.exceptions;

public class DuplicatedInstancePropertyException extends InstancePropertyException {

  public DuplicatedInstancePropertyException(String name, String property, Object key) {
    super(name, property, key);
  }

}
