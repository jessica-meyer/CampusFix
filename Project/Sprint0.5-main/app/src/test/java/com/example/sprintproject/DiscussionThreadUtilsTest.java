package com.example.sprintproject;

import static org.junit.Assert.assertEquals;

import com.example.sprintproject.model.DiscussionMessage;
import com.example.sprintproject.model.DiscussionThreadItem;
import com.example.sprintproject.util.DiscussionThreadUtils;
import com.google.firebase.Timestamp;

import org.junit.Test;

import java.util.Arrays;
import java.util.List;

public class DiscussionThreadUtilsTest {

    @Test
    public void buildThreadItems_ordersChronologicallyAndKeepsRepliesNested() {
        DiscussionMessage root = createMessage("m1", "", 100, 0, "Root");
        DiscussionMessage reply = createMessage("m2", "m1", 110, 0, "Reply");
        DiscussionMessage sibling = createMessage("m3", "", 120, 0, "Later root");

        List<DiscussionThreadItem> items = DiscussionThreadUtils.buildThreadItems(
                Arrays.asList(sibling, reply, root));

        assertEquals(3, items.size());
        assertEquals("m1", items.get(0).getMessage().getDocumentId());
        assertEquals(0, items.get(0).getDepth());
        assertEquals("m2", items.get(1).getMessage().getDocumentId());
        assertEquals(1, items.get(1).getDepth());
        assertEquals("m3", items.get(2).getMessage().getDocumentId());
        assertEquals(0, items.get(2).getDepth());
    }

    @Test
    public void mergeMessages_deduplicatesOverlapAndSortsNewestFirst() {
        DiscussionMessage original = createMessage("m1", "", 100, 0, "Old");
        DiscussionMessage updated = createMessage("m1", "", 100, 0, "Updated");
        DiscussionMessage newer = createMessage("m2", "", 200, 0, "New");

        List<DiscussionMessage> merged = DiscussionThreadUtils.mergeMessages(
                Arrays.asList(original),
                Arrays.asList(updated, newer));

        assertEquals(2, merged.size());
        assertEquals("m2", merged.get(0).getDocumentId());
        assertEquals("m1", merged.get(1).getDocumentId());
        assertEquals("Updated", merged.get(1).getContent());
    }

    @Test
    public void buildThreadItems_keepsDeletedParentSoRepliesAreNotOrphaned() {
        DiscussionMessage deletedParent = createMessage("m1", "", 100, 0, "");
        deletedParent.setDeleted(true);
        DiscussionMessage reply = createMessage("m2", "m1", 110, 0, "Still here");

        List<DiscussionThreadItem> items = DiscussionThreadUtils.buildThreadItems(
                Arrays.asList(reply, deletedParent));

        assertEquals(2, items.size());
        assertEquals("m1", items.get(0).getMessage().getDocumentId());
        assertEquals("Message deleted", items.get(0).getMessage().getDisplayContent());
        assertEquals("m2", items.get(1).getMessage().getDocumentId());
        assertEquals(1, items.get(1).getDepth());
    }

    private DiscussionMessage createMessage(String id,
                                            String parentId,
                                            long seconds,
                                            int nanos,
                                            String content) {
        DiscussionMessage message = new DiscussionMessage();
        message.setDocumentId(id);
        message.setParentMessageId(parentId);
        message.setContent(content);
        message.setCreatedAt(new Timestamp(seconds, nanos));
        return message;
    }
}
