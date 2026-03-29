package com.kyra.catalogsrv.rest.dtos.common;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class ErrorDto {

    private String error;

    private List<FieldErrorDto> fieldErrors;

    public ErrorDto(String error) {
        this.error = error;
    }

    public ErrorDto(List<FieldErrorDto> fieldErrors) {
        this.fieldErrors = fieldErrors;
    }

}
