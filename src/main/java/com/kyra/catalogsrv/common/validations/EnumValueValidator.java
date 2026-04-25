package com.kyra.catalogsrv.common.validations;

import com.kyra.catalogsrv.common.validations.anotations.ValidEnum;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.Arrays;

public class EnumValueValidator implements ConstraintValidator<ValidEnum, String> {

  private Class<? extends Enum<?>> enumClass;

  @Override
  public void initialize(ValidEnum annotation) {
    this.enumClass = annotation.enumClass();
  }


  @Override
  public boolean isValid(String value, ConstraintValidatorContext context) {

    if (value == null) {
      return true;
    }

    return Arrays.stream(enumClass.getEnumConstants())
        .anyMatch(enumConstant -> enumConstant.name().equals(value));
  }
}
