package com.kyra.catalogsrv.rest.controlleradvices;

import com.kyra.catalogsrv.i18n.I18NExceptionConstants;
import com.kyra.catalogsrv.model.exceptions.*;
import com.kyra.catalogsrv.rest.dtos.common.ErrorDto;
import com.kyra.catalogsrv.rest.dtos.common.ErrorMapper;
import com.kyra.catalogsrv.rest.dtos.common.FieldErrorDto;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

@RestControllerAdvice
@AllArgsConstructor
@Slf4j
public class CommonControllerAdvice {

    private final ErrorMapper errorMapper;

    /* Kyra Catalog common exceptions */

    @ExceptionHandler(InstanceNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErrorDto handleInstanceNotFoundException(InstanceNotFoundException exception, Locale locale) {
        return errorMapper.fromInstanceException(exception, I18NExceptionConstants.INSTANCE_NOT_FOUND, locale);
    }

    @ExceptionHandler(InstancePropertyNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErrorDto handleInstancePropertyNotFoundException(InstancePropertyNotFoundException exception, Locale locale) {
        return errorMapper.fromInstancePropertyException(exception, I18NExceptionConstants.INSTANCE_PROPERTY_NOT_FOUND, locale);
    }

    /* Generic exceptions */

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorDto handleMethodArgumentNotValidException(MethodArgumentNotValidException exception) {

        List<FieldErrorDto> fieldErrors = exception.getBindingResult().getFieldErrors().stream()
                .map(error -> new FieldErrorDto(error.getField(), error.getDefaultMessage())).collect(Collectors.toList());

        return new ErrorDto(fieldErrors);

    }

    @ExceptionHandler(UnsupportedOperationException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorDto handleUnsupportedOperationException(UnsupportedOperationException exception, Locale locale) {
        return errorMapper.fromException(I18NExceptionConstants.UNSUPPORTED_OPERATION, locale);
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ErrorDto handleException(Exception exception, Locale locale) {
        log.error(exception.getMessage(), exception);
        return errorMapper.fromException(I18NExceptionConstants.INTERNAL_ERROR, locale);
    }

}
