package com.example.sprintproject;

import org.junit.Test;

import static org.junit.Assert.*;

import com.example.sprintproject.model.RegValidator;

public class AccountViewModelTest {

    //Jessica
    @Test
    public void register_invalidEmail() {
        String result = RegValidator.getValidationError("test email", "password123");
        assertEquals("Email has a whitespace. Please write your correct email.", result);
    }

    //Jessica
    @Test
    public void register_invalidPassword() {
        String result = RegValidator.getValidationError("test@email.com", null);
        assertEquals("Password is null. Please write your correct password.", result);
    }
}
