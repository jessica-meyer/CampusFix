package com.example.sprintproject.model;
import java.util.ArrayList;
import java.util.List;

public class RegValidator {

    public static String getValidationError(String email, String password) {
        List<ValidationRule> emailRules = new ArrayList<>();
        emailRules.add(new NotNullRule("Email is null. Please write your correct email."));
        emailRules.add(new NotEmptyRule("Email is empty. Please write your correct email."));
        emailRules.add(new NoWhitespaceRule("Email has a whitespace. "
                + "Please write your correct email."));

        String emailError = validate(email, emailRules);
        if (emailError != null) {
            return emailError;
        }

        List<ValidationRule> passwordRules = new ArrayList<>();
        passwordRules.add(new NotNullRule("Password is null. "
                + "Please write your correct password."));
        passwordRules.add(new NotEmptyRule("Password is empty. "
                + "Please write your correct password."));
        passwordRules.add(new NoWhitespaceRule("Password has a whitespace. "
                + "Please write your correct password."));

        return validate(password, passwordRules);
    }

    private static String validate(String value, List<ValidationRule> rules) {
        for (ValidationRule rule : rules) {
            String error = rule.validate(value);
            if (error != null) {
                return error;
            }
        }
        return null;
    }

    interface ValidationRule {
        String validate(String value);
    }

    static class NotNullRule implements ValidationRule {
        private final String message;

        NotNullRule(String message) {
            this.message = message;
        }

        @Override
        public String validate(String value) {
            return value == null ? message : null;
        }
    }

    static class NotEmptyRule implements ValidationRule {
        private final String message;

        NotEmptyRule(String message) {
            this.message = message;
        }

        @Override
        public String validate(String value) {
            return value != null && value.isEmpty() ? message : null;
        }
    }

    static class NoWhitespaceRule implements ValidationRule {
        private final String message;

        NoWhitespaceRule(String message) {
            this.message = message;
        }

        @Override
        public String validate(String value) {
            return value != null && value.contains(" ") ? message : null;
        }
    }
}