package com.kyra.catalogsrv.core.domain.catalog;

import com.kyra.catalogsrv.core.domain.exceptions.InvalidEnumValueException;

public enum BookSourcePlugin {

  GOOGLE,
  HARDCOVER;

  public static BookSourcePlugin fromValue(String name) {
    try {
      return BookSourcePlugin.valueOf(name);
    } catch (IllegalArgumentException | NullPointerException e) {
      throw new InvalidEnumValueException(name);
    }
  }


}
