package com.example.sprintproject;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

import com.example.sprintproject.util.LanguageManager;

public class LanguageManagerTest {
    // Sabin Choi
    @Test
    public void getLanguageReturnsCorrectLanguage() {
        LanguageManager.SupportedLanguage english = LanguageManager.getLanguage("en");
        LanguageManager.SupportedLanguage spanish = LanguageManager.getLanguage("es");

        assertEquals(LanguageManager.SupportedLanguage.SPANISH, spanish);
        assertEquals("Español", spanish.getDisplayName());
        assertEquals("Spanish", spanish.getEnglishName());

        assertEquals(LanguageManager.SupportedLanguage.ENGLISH, english);
        assertEquals("English", english.getDisplayName());
        assertEquals("English", english.getEnglishName());
    }

    // Sabin Choi
    @Test
    public void getLanguageReturnsEnglishAsDefault() {
        LanguageManager.SupportedLanguage unknown = LanguageManager.getLanguage("zz");
        LanguageManager.SupportedLanguage nullCode = LanguageManager.getLanguage(null);
        LanguageManager.SupportedLanguage empty = LanguageManager.getLanguage("");

        assertEquals(LanguageManager.SupportedLanguage.ENGLISH, unknown);
        assertEquals(LanguageManager.SupportedLanguage.ENGLISH, nullCode);
        assertEquals(LanguageManager.SupportedLanguage.ENGLISH, empty);
    }
}
