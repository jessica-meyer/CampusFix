package com.example.sprintproject;

import static org.junit.Assert.*;

import com.example.sprintproject.model.UserAccountModel;

import org.junit.Test;

public class UserAccountModelTest {

    // Sabin Choi
    @Test
    public void singletonTestReturningSameInstance() {
        UserAccountModel first = UserAccountModel.getInstance();
        UserAccountModel second = UserAccountModel.getInstance();
        assertSame(first, second);
    }

    // Sabin Choi
    @Test
    public void setCurrentUserUserNameTest() {
        UserAccountModel.setCurrentUser("test@email.com", "pass123", "uid123", "testUserName", false);
        assertEquals("testUserName", UserAccountModel.getInstance().getUsername());
    }

    //Alex Carroll
    @Test
    public void checkIsStaff() {
        UserAccountModel.setCurrentUser(
                "admin@email.com",
                "password123",
                "uid999",
                "adminUser",
                true
        );

        UserAccountModel user = UserAccountModel.getInstance();

        assertTrue(user.isAdmin());
    }

    //Alex Carroll
    @Test
    public void checkIsNotStaff() {
        UserAccountModel.setCurrentUser(
                "normal@email.com",
                "password123",
                "uid123",
                "normalUser",
                false
        );

        UserAccountModel user = UserAccountModel.getInstance();

        assertFalse(user.isAdmin());
    }

    //Alex Carroll
    @Test
    public void setEmailTest() {
        UserAccountModel user = new UserAccountModel();
        user.setEmail("new@email.com");
        assertEquals("new@email.com", user.getEmail());
    }
}
