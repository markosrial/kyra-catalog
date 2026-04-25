package com.kyra.catalogsrv.common.validations;

import com.kyra.catalogsrv.common.validations.anotations.ValidISOLocale;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.Arrays;
import java.util.Locale;

public class ISOLocaleValidator implements ConstraintValidator<ValidISOLocale, String> {

  @Override
  public boolean isValid(String localeString, ConstraintValidatorContext context) {
    if (localeString == null || localeString.isBlank()) {
      return true;
    }

    return Arrays.asList(Locale.getISOLanguages()).contains(localeString);
  }
}
