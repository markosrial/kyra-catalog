package com.kyra.catalogsrv.core.domain.exceptions;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class BatchLimitExceededException extends Exception {

  private final int batchLimit;

}
