package com.example.sprintproject.model;

import java.util.ArrayList;
import java.util.List;

public class RegValidator {

    private final List<ValidationStrategy> strategies;

    private RegValidator(List<ValidationStrategy> strategies) {
        this.strategies = strategies;
    }

    public static String getValidationError(String email, String password) {
        RegValidator emailValidator = new RegValidator(buildEmailStrategies());
        String emailError = emailValidator.validate(email);
        if (emailError != null) {
            return emailError;
        }

        RegValidator passwordValidator = new RegValidator(buildPasswordStrategies());
        return passwordValidator.validate(password);
    }

    private String validate(String value) {
        for (ValidationStrategy strategy : strategies) {
            String error = strategy.validate(value);
            if (error != null) {
                return error;
            }
        }
        return null;
    }

    private static List<ValidationStrategy> buildEmailStrategies() {
        List<ValidationStrategy> emailStrategies = new ArrayList<>();
        final String email = "Email";
        emailStrategies.add(new NotNullStrategy(email));
        emailStrategies.add(new NotEmptyStrategy(email));
        emailStrategies.add(new NoWhitespaceStrategy(email));
        return emailStrategies;
    }

    private static List<ValidationStrategy> buildPasswordStrategies() {
        List<ValidationStrategy> passwordStrategies = new ArrayList<>();
        final String password = "Password";
        passwordStrategies.add(new NotNullStrategy(password));
        passwordStrategies.add(new NotEmptyStrategy(password));
        passwordStrategies.add(new NoWhitespaceStrategy(password));
        return passwordStrategies;
    }

    interface ValidationStrategy {
        String validate(String value);
    }

    static class NotNullStrategy implements ValidationStrategy {
        private final String fieldName;

        NotNullStrategy(String fieldName) {
            this.fieldName = fieldName;
        }

        @Override
        public String validate(String value) {
            if (value == null) {
                return fieldName + " is null. Please write your correct "
                        + fieldName.toLowerCase() + ".";
            }
            return null;
        }
    }

    static class NotEmptyStrategy implements ValidationStrategy {
        private final String fieldName;

        NotEmptyStrategy(String fieldName) {
            this.fieldName = fieldName;
        }

        @Override
        public String validate(String value) {
            if (value != null && value.isEmpty()) {
                return fieldName + " is empty. Please write your correct "
                        + fieldName.toLowerCase() + ".";
            }
            return null;
        }
    }

    static class NoWhitespaceStrategy implements ValidationStrategy {
        private final String fieldName;

        NoWhitespaceStrategy(String fieldName) {
            this.fieldName = fieldName;
        }

        @Override
        public String validate(String value) {
            if (value != null && value.contains(" ")) {
                return fieldName + " has a whitespace. Please write your correct "
                        + fieldName.toLowerCase() + ".";
            }
            return null;
        }
    }
}