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
}
