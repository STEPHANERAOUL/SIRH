package com.todayholding.sirh.security;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

/**
 * Annotation pour valider les mots de passe selon les règles de sécurité.
 */
@Documented
@Constraint(validatedBy = PasswordValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidPassword {
    String message() default "Le mot de passe ne respecte pas les règles de sécurité";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
