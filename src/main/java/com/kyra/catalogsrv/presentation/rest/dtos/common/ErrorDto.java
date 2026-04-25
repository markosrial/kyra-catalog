package com.kyra.catalogsrv.presentation.rest.dtos.common;

import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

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
