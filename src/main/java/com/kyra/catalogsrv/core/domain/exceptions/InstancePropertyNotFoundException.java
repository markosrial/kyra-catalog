package com.kyra.catalogsrv.core.domain.exceptions;

public class InstancePropertyNotFoundException extends InstancePropertyException {

  public InstancePropertyNotFoundException(String name, String property, Object key) {
    super(name, property, key);
  }

}


