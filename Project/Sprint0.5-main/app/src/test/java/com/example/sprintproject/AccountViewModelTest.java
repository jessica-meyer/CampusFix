package com.example.sprintproject;

import org.junit.Test;

import static org.junit.Assert.*;

import android.service.autofill.RegexValidator;

import com.example.sprintproject.model.RegValidator;

public class AccountViewModelTest {

    //Jessica
    @Test
    public void registerWhitespaceEmail() {
        String result = RegValidator.getValidationError("test email", "password123");
        assertEquals("Email has a whitespace. Please write your correct email.", result);
    }

    //Jessica
    @Test
    public void registerNullPassword() {
        String result = RegValidator.getValidationError("test@email.com", null);
        assertEquals("Password is null. Please write your correct password.", result);
    }

    //Lucas
    @Test
    public void registerNullEmail() {
        String result = RegValidator.getValidationError(null, "placeholder");
        assertEquals("Email is null. Please write your correct email.", result);
    }

    //Lucas
    @Test
    public void registerEmptyPassword() {
        String result = RegValidator.getValidationError("placeholder@gmail.com", "");
        assertEquals("Password is empty. Please write your correct password.", result);
    }
}
