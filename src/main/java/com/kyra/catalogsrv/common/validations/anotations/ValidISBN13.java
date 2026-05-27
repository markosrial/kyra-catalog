package com.kyra.catalogsrv.common.validations.anotations;

import com.kyra.catalogsrv.common.validations.ISBN13Validator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Constraint(validatedBy = ISBN13Validator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidISBN13 {

  String message() default "{validation.isbn13.invalid}";

  Class<?>[] groups() default {};

  Class<? extends Payload>[] payload() default {};


}
