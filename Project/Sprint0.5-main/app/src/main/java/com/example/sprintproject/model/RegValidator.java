package com.example.sprintproject.model;

public class RegValidator {
    public static String getValidationError(String email, String password) {
        // email null verify
        if (email == null) {
            return "Email is null. Please write your correct email.";
        }
        // email empty verify
        if (email.isEmpty()) {
            return "Email is empty. Please write your correct email.";
        }
        // email whitespace verify
        if (email.contains(" ")) {
            return "Email has a whitespace. Please write your correct email.";
        }
        // password null verify
        if (password == null) {
            return "Password is null. Please write your correct password.";
        }
        // password empty verify
        if (password.isEmpty()) {
            return "Password is empty. Please write your correct password.";
        }
        // password whitespace verify
        if (password.contains(" ")) {
            return "Password has a whitespace. Please write your correct password.";
        }
        return null;
    }
}
