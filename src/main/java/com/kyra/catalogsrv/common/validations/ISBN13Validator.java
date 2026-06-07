package com.kyra.catalogsrv.common.validations;

import com.kyra.catalogsrv.common.utils.BookUtils;
import com.kyra.catalogsrv.common.validations.anotations.ValidISBN13;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.regex.Pattern;

public class ISBN13Validator implements ConstraintValidator<ValidISBN13, String> {

  private static final Pattern ISBN13_PATTERN = BookUtils.ISBN13_PATTERN;

  @Override
  public boolean isValid(String isbn, ConstraintValidatorContext context) {
    if (isbn == null || isbn.isBlank()) {
      return true;
    }

    return ISBN13_PATTERN.matcher(isbn).matches();
  }


}
