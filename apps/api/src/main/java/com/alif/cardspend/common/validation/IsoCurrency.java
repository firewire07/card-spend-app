package com.alif.cardspend.common.validation;

import static java.lang.annotation.ElementType.FIELD;
import static java.lang.annotation.ElementType.PARAMETER;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

import java.lang.annotation.Documented;
import java.lang.annotation.Retention;
import java.lang.annotation.Target;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

@Documented
@Constraint(validatedBy = IsoCurrencyValidator.class)
@Target({ FIELD, PARAMETER })
@Retention(RUNTIME)
public @interface IsoCurrency {

    String message() default "must be an ISO 4217 currency code, e.g. MYR";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
