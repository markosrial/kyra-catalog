package com.kyra.catalogsrv.common.validations.anotations;

import com.kyra.catalogsrv.common.validations.ISOLocaleValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Constraint(validatedBy = ISOLocaleValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidISOLocale {

  String message() default "{validation.iso639-2.invalid}";

  Class<?>[] groups() default {};

  Class<? extends Payload>[] payload() default {};


}
