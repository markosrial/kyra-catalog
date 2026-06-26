package com.kyra.catalogsrv.presentation.rest.controlleradvices;

import com.kyra.catalogsrv.core.domain.tracking.exceptions.InvalidTrackerCommandException;
import com.kyra.catalogsrv.core.domain.tracking.exceptions.InvalidTrackerDatesException;
import com.kyra.catalogsrv.i18n.I18NExceptionConstants;
import com.kyra.catalogsrv.presentation.rest.TrackingController;
import com.kyra.catalogsrv.presentation.rest.dtos.common.ErrorDto;
import com.kyra.catalogsrv.presentation.rest.dtos.common.ErrorMapper;
import java.util.Locale;
import lombok.AllArgsConstructor;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;


@RestControllerAdvice(assignableTypes = TrackingController.class)
@Order(Ordered.HIGHEST_PRECEDENCE)
@AllArgsConstructor
public class TrackingControllerAdvice {

  private final ErrorMapper errorMapper;

  @ExceptionHandler(InvalidTrackerCommandException.class)
  @ResponseStatus(HttpStatus.BAD_REQUEST)
  public ErrorDto handleInvalidTrackerCommandException(
      InvalidTrackerCommandException exception, Locale locale) {
    return errorMapper.fromException(I18NExceptionConstants.INVALID_TRACKER_COMMAND, locale);
  }

  @ExceptionHandler(InvalidTrackerDatesException.class)
  @ResponseStatus(HttpStatus.BAD_REQUEST)
  public ErrorDto handleInvalidTrackerDatesException(
      InvalidTrackerDatesException exception, Locale locale) {
    return errorMapper.fromInvalidTrackerDatesException(exception,
        I18NExceptionConstants.INVALID_TRACKER_DATES, locale);
  }

}