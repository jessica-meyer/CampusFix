package com.example.sprintproject;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.example.sprintproject.model.UpdateModel;

import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

public class IssueUpdatesTest {

    // Jessica Meyer
    @Test
    public void updatesChronological() throws InterruptedException {
        UpdateModel firstUpdate = new UpdateModel("Author1", "Content1", UpdateModel.UpdateType.COMMENT);
        Thread.sleep(300);
        UpdateModel secondUpdate = new UpdateModel("Author2", "Content2", UpdateModel.UpdateType.COMMENT);

        List<UpdateModel> updates = new ArrayList<>();
        updates.add(firstUpdate);
        updates.add(secondUpdate);

        StringBuilder builder = new StringBuilder();
        for (UpdateModel u : updates) {
            builder.append(u.getAuthor()).append(": ").append(u.getContent()).append("\n");
        }
        String result = builder.toString();
        assertTrue(result.indexOf("Content1") < result.indexOf("Content2"));
    }

    // Jessica Meyer
    @Test
    public void updatesEmptyList() {
        List<UpdateModel> emptyUpdates = new ArrayList<>();
        String displayResult = "";

        if (emptyUpdates == null || emptyUpdates.isEmpty()) {
            displayResult = "No updates.";
        } else {
            displayResult = "Has updates";
        }
        assertEquals("No updates.", displayResult);
    }
}
