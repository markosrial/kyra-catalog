package com.kyra.catalogsrv.core.domain.exceptions;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class InvalidEnumValueException extends IllegalArgumentException {

  private final String enumValue;

}
