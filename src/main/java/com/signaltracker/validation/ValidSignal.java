package com.signaltracker.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = SignalValidator.class)
@Documented
public @interface ValidSignal {

    String message() default "Invalid signal data";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
