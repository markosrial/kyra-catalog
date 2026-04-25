package com.kyra.catalogsrv.common.validations.anotations;

import com.kyra.catalogsrv.common.validations.EnumValueValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Constraint(validatedBy = EnumValueValidator.class)
@Target({ElementType.TYPE_USE, ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidEnum {

  Class<? extends Enum<?>> enumClass();

  String message() default "{validation.enum.invalid}";

  Class<?>[] groups() default {};

  Class<? extends Payload>[] payload() default {};
}
