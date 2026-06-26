package com.kyra.catalogsrv.presentation.rest.controlleradvices;

import com.kyra.catalogsrv.core.domain.exceptions.BatchLimitExceededException;
import com.kyra.catalogsrv.core.domain.exceptions.DuplicatedInstancePropertyException;
import com.kyra.catalogsrv.core.domain.exceptions.InstanceNotFoundException;
import com.kyra.catalogsrv.core.domain.exceptions.InstancePropertyNotFoundException;
import com.kyra.catalogsrv.core.domain.exceptions.InvalidEnumValueException;
import com.kyra.catalogsrv.core.domain.exceptions.UnmodifiableInstancePropertyException;
import com.kyra.catalogsrv.i18n.I18NExceptionConstants;
import com.kyra.catalogsrv.presentation.rest.dtos.common.ErrorDto;
import com.kyra.catalogsrv.presentation.rest.dtos.common.ErrorMapper;
import com.kyra.catalogsrv.presentation.rest.dtos.common.FieldErrorDto;
import jakarta.validation.ConstraintViolationException;
import java.util.List;
import java.util.Locale;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
@AllArgsConstructor
@Slf4j
public class CommonControllerAdvice {

  private final ErrorMapper errorMapper;

  /* Kyra Catalog common exceptions */

  @ExceptionHandler(BatchLimitExceededException.class)
  @ResponseStatus(HttpStatus.BAD_REQUEST)
  public ErrorDto handleInstancePropertyNotFoundException(BatchLimitExceededException exception,
      Locale locale) {
    return errorMapper.fromException(I18NExceptionConstants.BATCH_LIMIT_EXCEEDED,
        new Object[]{exception.getBatchLimit()}, locale);
  }

  @ExceptionHandler(InvalidEnumValueException.class)
  @ResponseStatus(HttpStatus.BAD_REQUEST)
  public ErrorDto handleInvalidEnumValueException(InvalidEnumValueException exception,
      Locale locale) {
    return errorMapper.fromException(I18NExceptionConstants.INVALID_ENUM_VALUE,
        new Object[]{exception.getEnumValue()}, locale);
  }

  @ExceptionHandler(DuplicatedInstancePropertyException.class)
  @ResponseStatus(HttpStatus.CONFLICT)
  public ErrorDto handleDuplicateInstancePropertyException(
      DuplicatedInstancePropertyException exception, Locale locale) {
    return errorMapper.fromInstancePropertyException(exception,
        I18NExceptionConstants.DUPLICATED_INSTANCE_PROPERTY, locale);
  }

  @ExceptionHandler(InstanceNotFoundException.class)
  @ResponseStatus(HttpStatus.NOT_FOUND)
  public ErrorDto handleInstanceNotFoundException(InstanceNotFoundException exception,
      Locale locale) {
    return errorMapper.fromInstanceException(exception, I18NExceptionConstants.INSTANCE_NOT_FOUND,
        locale);
  }

  @ExceptionHandler(InstancePropertyNotFoundException.class)
  @ResponseStatus(HttpStatus.NOT_FOUND)
  public ErrorDto handleInstancePropertyNotFoundException(
      InstancePropertyNotFoundException exception, Locale locale) {
    return errorMapper.fromInstancePropertyException(exception,
        I18NExceptionConstants.INSTANCE_PROPERTY_NOT_FOUND, locale);
  }

  @ExceptionHandler(UnmodifiableInstancePropertyException.class)
  @ResponseStatus(HttpStatus.BAD_REQUEST)
  public ErrorDto handleUnmodifiableInstancePropertyException(
      UnmodifiableInstancePropertyException exception, Locale locale) {
    return errorMapper.fromUnmodifiableInstancePropertyException(exception,
        I18NExceptionConstants.UNMODIFIABLE_INSTANCE_PROPERTY, locale);
  }

  /* Generic exceptions */

  @ExceptionHandler(MethodArgumentNotValidException.class)
  @ResponseStatus(HttpStatus.BAD_REQUEST)
  public ErrorDto handleMethodArgumentNotValidException(MethodArgumentNotValidException exception) {

    List<FieldErrorDto> fieldErrors = exception.getBindingResult().getFieldErrors().stream()
        .map(error -> new FieldErrorDto(error.getField(), error.getDefaultMessage()))
        .toList();

    return new ErrorDto(fieldErrors);

  }

  @ExceptionHandler(ConstraintViolationException.class)
  @ResponseStatus(HttpStatus.BAD_REQUEST)
  public ErrorDto handleConstraintViolationException(ConstraintViolationException exception) {

    List<FieldErrorDto> fieldErrors = exception.getConstraintViolations().stream()
        .map(error -> new FieldErrorDto(error.getPropertyPath().toString(), error.getMessage()))
        .toList();

    return new ErrorDto(fieldErrors);

  }

  @ExceptionHandler(MissingServletRequestParameterException.class)
  @ResponseStatus(HttpStatus.BAD_REQUEST)
  public ErrorDto handleMissingServletRequestParameterException(
      MissingServletRequestParameterException exception) {
    return new ErrorDto(exception.getLocalizedMessage());
  }

  @ExceptionHandler(MethodArgumentTypeMismatchException.class)
  @ResponseStatus(HttpStatus.BAD_REQUEST)
  public ErrorDto handleMethodArgumentTypeMismatchException(
      MethodArgumentTypeMismatchException exception) {
    return new ErrorDto(exception.getLocalizedMessage());
  }

  @ExceptionHandler(AccessDeniedException.class)
  @ResponseStatus(HttpStatus.FORBIDDEN)
  public void handleAccessDeniedException() {
    // Nothing to do here, just return the FORBIDDEN error code
  }

  @ExceptionHandler(UnsupportedOperationException.class)
  @ResponseStatus(HttpStatus.UNPROCESSABLE_ENTITY)
  public ErrorDto handleUnsupportedOperationException(UnsupportedOperationException exception,
      Locale locale) {
    return errorMapper.fromException(I18NExceptionConstants.UNSUPPORTED_OPERATION, locale);
  }

  @ExceptionHandler(Exception.class)
  @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
  public ErrorDto handleException(Exception exception, Locale locale) {
    log.error(exception.getMessage(), exception);
    return errorMapper.fromException(I18NExceptionConstants.INTERNAL_ERROR, locale);
  }

}
