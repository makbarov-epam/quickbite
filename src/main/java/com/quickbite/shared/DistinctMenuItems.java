package com.quickbite.shared;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = DistinctMenuItemsValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface DistinctMenuItems {
    String message() default "each menu item may appear only once";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
