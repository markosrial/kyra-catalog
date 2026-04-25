package com.kyra.catalogsrv.presentation.rest.controlleradvices;

import com.kyra.catalogsrv.core.domain.retrieval.exceptions.UnprocessableRetrievalParamsException;
import com.kyra.catalogsrv.core.domain.retrieval.exceptions.UnsupportedRetrievalParamsException;
import com.kyra.catalogsrv.i18n.I18NExceptionConstants;
import com.kyra.catalogsrv.presentation.rest.BookRetrievalController;
import com.kyra.catalogsrv.presentation.rest.dtos.common.ErrorDto;
import com.kyra.catalogsrv.presentation.rest.dtos.common.ErrorMapper;
import java.util.Locale;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;


@RestControllerAdvice(assignableTypes = BookRetrievalController.class)
@AllArgsConstructor
public class BookRetrievalControllerAdvice {

  private final ErrorMapper errorMapper;

  @ExceptionHandler(UnprocessableRetrievalParamsException.class)
  @ResponseStatus(HttpStatus.UNPROCESSABLE_ENTITY)
  public ErrorDto handleUnprocessableRetrievalParamsException(
      UnprocessableRetrievalParamsException exception, Locale locale) {
    return errorMapper.fromException(I18NExceptionConstants.UNPROCESSABLE_RETRIEVAL_PARAMS,
        new Object[]{exception.getPlugin()}, locale);
  }

  @ExceptionHandler(UnsupportedRetrievalParamsException.class)
  @ResponseStatus(HttpStatus.BAD_REQUEST)
  public ErrorDto handleUnsupportedRetrievalSearchParams(
      UnsupportedRetrievalParamsException exception, Locale locale) {
    return errorMapper.fromException(I18NExceptionConstants.UNSUPPORTED_RETRIEVAL_PARAMS, locale);
  }

}