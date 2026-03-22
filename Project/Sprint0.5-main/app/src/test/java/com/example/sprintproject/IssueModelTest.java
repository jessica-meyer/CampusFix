package com.example.sprintproject;

import static org.junit.Assert.*;

import com.example.sprintproject.model.IssueModel;

import org.junit.Test;

import java.lang.reflect.Field;

public class IssueModelTest {

    @Test
    //Bate-Enow Johnson-Agborsangaya
    public void setAndGetCategoryTest() throws Exception {
        IssueModel issue = new IssueModel();

        Field field = IssueModel.class.getDeclaredField("category");
        field.setAccessible(true);
        field.set(issue, "Maintenance");

        assertEquals("Maintenance", issue.getCategory());
    }

    @Test
    //Bate-Enow Johnson-Agborsangaya
    public void setAndGetStatusTest() throws Exception {
        IssueModel issue = new IssueModel();

        Field field = IssueModel.class.getDeclaredField("status");
        field.setAccessible(true);
        field.set(issue, "Open");

        assertEquals("Open", issue.getStatus());
    }
}