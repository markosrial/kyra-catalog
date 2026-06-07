package com.kyra.catalogsrv.core.domain.exceptions;

public class InstanceNotFoundException extends InstanceException {

  public InstanceNotFoundException(String name, Object key) {
    super(name, key);
  }

}
