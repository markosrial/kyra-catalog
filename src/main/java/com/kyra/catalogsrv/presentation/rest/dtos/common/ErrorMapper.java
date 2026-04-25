package com.kyra.catalogsrv.presentation.rest.dtos.common;

import com.kyra.catalogsrv.core.domain.exceptions.InstanceException;
import com.kyra.catalogsrv.core.domain.exceptions.InstancePropertyException;
import java.util.Locale;
import lombok.AllArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Component;

@Component
@AllArgsConstructor
public class ErrorMapper {

  private MessageSource messageSource;

  public ErrorDto fromException(String exceptionCode, Locale locale) {

    String errorMessage = messageSource.getMessage(exceptionCode, null, exceptionCode, locale);

    return new ErrorDto(errorMessage);

  }

  public ErrorDto fromException(String exceptionCode, Object[] args, Locale locale) {

    String errorMessage = messageSource.getMessage(exceptionCode, args, exceptionCode, locale);

    return new ErrorDto(errorMessage);

  }

  public ErrorDto fromInstanceException(InstanceException exception, String exceptionCode,
      Locale locale) {

    String name = messageSource.getMessage(exception.getName(), null, exception.getName(), locale);
    String errorMessage = messageSource.getMessage(exceptionCode,
        new Object[]{name, exception.getKey().toString()},
        exceptionCode, locale);

    return new ErrorDto(errorMessage);

  }

  public ErrorDto fromInstancePropertyException(InstancePropertyException exception,
      String exceptionCode, Locale locale) {

    String name = messageSource.getMessage(exception.getName(), null, exception.getName(), locale);
    String property = messageSource.getMessage(exception.getProperty(), null,
        exception.getProperty(), locale);
    String errorMessage = messageSource.getMessage(exceptionCode,
        new Object[]{name, property, exception.getKey().toString()},
        exceptionCode, locale);

    return new ErrorDto(errorMessage);

  }


}
