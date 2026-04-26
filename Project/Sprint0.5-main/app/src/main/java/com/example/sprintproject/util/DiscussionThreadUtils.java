package com.example.sprintproject.util;

import com.example.sprintproject.model.DiscussionMessage;
import com.example.sprintproject.model.DiscussionThreadItem;
import com.google.firebase.Timestamp;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class DiscussionThreadUtils {
    private DiscussionThreadUtils() {
    }

    public static List<DiscussionMessage> mergeMessages(List<DiscussionMessage> current,
                                                        List<DiscussionMessage> incoming) {
        Map<String, DiscussionMessage> byId = new LinkedHashMap<>();
        addAll(byId, current);
        addAll(byId, incoming);

        List<DiscussionMessage> merged = new ArrayList<>(byId.values());
        Collections.sort(merged, reverseChronologicalComparator());
        return merged;
    }

    public static List<DiscussionThreadItem> buildThreadItems(List<DiscussionMessage> messages) {
        if (messages == null || messages.isEmpty()) {
            return new ArrayList<>();
        }

        Map<String, DiscussionMessage> byId = new LinkedHashMap<>();
        for (DiscussionMessage message : messages) {
            if (message != null && message.getDocumentId() != null) {
                byId.put(message.getDocumentId(), message);
            }
        }

        List<DiscussionMessage> chronological = new ArrayList<>(byId.values());
        Collections.sort(chronological, chronologicalComparator());

        Map<String, List<DiscussionMessage>> childrenByParent = new LinkedHashMap<>();
        List<DiscussionMessage> roots = new ArrayList<>();

        for (DiscussionMessage message : chronological) {
            String parentId = sanitize(message.getParentMessageId());
            if (parentId.isEmpty() || !byId.containsKey(parentId)) {
                roots.add(message);
                continue;
            }

            List<DiscussionMessage> children = childrenByParent.get(parentId);
            if (children == null) {
                children = new ArrayList<>();
                childrenByParent.put(parentId, children);
            }
            children.add(message);
        }

        List<DiscussionThreadItem> items = new ArrayList<>();
        for (DiscussionMessage root : roots) {
            appendThread(root, 0, childrenByParent, items);
        }
        return items;
    }

    private static void appendThread(DiscussionMessage message,
                                     int depth,
                                     Map<String, List<DiscussionMessage>> childrenByParent,
                                     List<DiscussionThreadItem> output) {
        output.add(new DiscussionThreadItem(message, depth));

        List<DiscussionMessage> children = childrenByParent.get(message.getDocumentId());
        if (children == null || children.isEmpty()) {
            return;
        }

        for (DiscussionMessage child : children) {
            appendThread(child, depth + 1, childrenByParent, output);
        }
    }

    private static void addAll(Map<String, DiscussionMessage> byId,
                               List<DiscussionMessage> source) {
        if (source == null) {
            return;
        }

        for (DiscussionMessage message : source) {
            if (message == null || message.getDocumentId() == null) {
                continue;
            }
            byId.put(message.getDocumentId(), message);
        }
    }

    private static Comparator<DiscussionMessage> chronologicalComparator() {
        return (left, right) -> {
            int timeCompare = compareTimestamps(left.getCreatedAt(), right.getCreatedAt());
            if (timeCompare != 0) {
                return timeCompare;
            }
            return safe(left.getDocumentId()).compareTo(safe(right.getDocumentId()));
        };
    }

    private static Comparator<DiscussionMessage> reverseChronologicalComparator() {
        return (left, right) -> {
            int timeCompare = compareTimestamps(right.getCreatedAt(), left.getCreatedAt());
            if (timeCompare != 0) {
                return timeCompare;
            }
            return safe(right.getDocumentId()).compareTo(safe(left.getDocumentId()));
        };
    }

    private static int compareTimestamps(Timestamp left, Timestamp right) {
        if (left == null && right == null) {
            return 0;
        }
        if (left == null) {
            return -1;
        }
        if (right == null) {
            return 1;
        }
        return left.compareTo(right);
    }

    private static String sanitize(String value) {
        return value == null ? "" : value.trim();
    }

    private static String safe(String value) {
        return value == null ? "" : value;
    }
}
