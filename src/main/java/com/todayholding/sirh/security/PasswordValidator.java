package com.todayholding.sirh.security;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.util.regex.Pattern;

/**
 * Validateur de mots de passe selon les règles de sécurité.
 */
public class PasswordValidator implements ConstraintValidator<ValidPassword, String> {

    private static final Pattern UPPER_CASE = Pattern.compile("[A-Z]");
    private static final Pattern LOWER_CASE = Pattern.compile("[a-z]");
    private static final Pattern DIGIT = Pattern.compile("[0-9]");
    private static final Pattern SPECIAL_CHAR = Pattern.compile("[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>\\/?]");

    @Override
    public boolean isValid(String password, ConstraintValidatorContext context) {
        if (password == null || password.isEmpty()) {
            return false;
        }

        // Vérifier la longueur
        if (password.length() < 8 || password.length() > 100) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate("Le mot de passe doit contenir entre 8 et 100 caractères")
                    .addConstraintViolation();
            return false;
        }

        // Vérifier la présence d'une majuscule
        if (!UPPER_CASE.matcher(password).find()) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate("Le mot de passe doit contenir au moins une majuscule")
                    .addConstraintViolation();
            return false;
        }

        // Vérifier la présence d'une minuscule
        if (!LOWER_CASE.matcher(password).find()) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate("Le mot de passe doit contenir au moins une minuscule")
                    .addConstraintViolation();
            return false;
        }

        // Vérifier la présence d'un chiffre
        if (!DIGIT.matcher(password).find()) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate("Le mot de passe doit contenir au moins un chiffre")
                    .addConstraintViolation();
            return false;
        }

        // Vérifier la présence d'un caractère spécial
        if (!SPECIAL_CHAR.matcher(password).find()) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate("Le mot de passe doit contenir au moins un caractère spécial (!@#$%^&*()_+-=[]{};':\"\\|,.<>/?)")
                    .addConstraintViolation();
            return false;
        }

        return true;
    }
}
