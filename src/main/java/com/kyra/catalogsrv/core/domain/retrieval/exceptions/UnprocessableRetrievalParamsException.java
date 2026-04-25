package com.kyra.catalogsrv.core.domain.retrieval.exceptions;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class UnprocessableRetrievalParamsException extends RetrievalParamsException {

  protected final String plugin;

}
