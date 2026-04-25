package com.example.sprintproject;

import static org.junit.Assert.assertEquals;

import com.example.sprintproject.model.UpdateModel;
import com.example.sprintproject.view.AuditLogFragment;
import com.google.firebase.Timestamp;

import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

public class AuditLogTest {

    // Jessica
    @Test
    public void testSortByDate() {
        List<UpdateModel> logs = new ArrayList<>();
        UpdateModel old = new UpdateModel("UserA", "Old", UpdateModel.UpdateType.COMMENT);
        old.setTimestamp(new Timestamp(1000, 0));
        UpdateModel recent = new UpdateModel("UserB", "New", UpdateModel.UpdateType.COMMENT);
        recent.setTimestamp(new Timestamp(5000, 0));
        logs.add(old);
        logs.add(recent);

        List<UpdateModel> result = AuditLogFragment.sortLogs(logs, "DATE");

        assertEquals("New", result.get(0).getContent());
        assertEquals("Old", result.get(1).getContent());
    }

    // Jessica
    @Test
    public void testSortByType() {
        List<UpdateModel> logs = new ArrayList<>();
        logs.add(new UpdateModel("User", "Status", UpdateModel.UpdateType.STATUS_CHANGE));
        logs.add(new UpdateModel("User", "Comment", UpdateModel.UpdateType.COMMENT));

        List<UpdateModel> result = AuditLogFragment.sortLogs(logs, "TYPE");

        assertEquals(UpdateModel.UpdateType.COMMENT, result.get(0).getType());
        assertEquals(UpdateModel.UpdateType.STATUS_CHANGE, result.get(1).getType());
    }
}
