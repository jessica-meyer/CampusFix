package com.example.sprintproject;
import com.example.sprintproject.model.IssueModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
public class AnalyticsUnitTest {
    // Lucas Park
    @Test
    public void testEmptyList() {
        List<IssueModel> issues = new ArrayList<>();
        Map<String, Integer> map = new HashMap<>();
        for (IssueModel issue : issues) {
            String priority = issue.getPriority();
            map.put(priority, map.getOrDefault(priority, 0) + 1);
            assertTrue(map.isEmpty());
        }
    }
    // Lucas Park
    @Test
    public void priorityMapTest() {
        List<IssueModel> issues = new ArrayList<>();
        IssueModel test1 = new IssueModel();
        test1.setPriority("Low");
        IssueModel test2 = new IssueModel();
        test2.setPriority("Medium");
        IssueModel test3 = new IssueModel();
        test3.setPriority("High");
        IssueModel test4 = new IssueModel();
        test4.setPriority("High");
        issues.add(test1);
        issues.add(test2);
        issues.add(test3);
        issues.add(test4);
        Map<String, Integer> map = new HashMap<>();
        for (IssueModel issue : issues) {
            String priority = issue.getPriority();
            map.put(priority, map.getOrDefault(priority, 0) + 1);
        }
        assertEquals(1, map.get("Low").intValue());
        assertEquals(1, map.get("Medium").intValue());
        assertEquals(2, map.get("High").intValue());
    }
}
