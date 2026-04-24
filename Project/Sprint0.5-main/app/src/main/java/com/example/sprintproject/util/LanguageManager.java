package com.example.sprintproject.util;

import android.content.Context;
import android.content.SharedPreferences;

public class LanguageManager {
    private static final String PREFS_NAME = "campusfix_prefs";
    private static final String SEL_LANGUAGE = "selected_language";
    private static final String DEFAULT_LANGUAGE = "en";

    public enum SupportedLanguage {
        ENGLISH("en", "English", "English"),
        SPANISH("es", "Español", "Spanish");

        private final String code;
        private final String displayName;
        private final String englishName;

        SupportedLanguage(String code, String displayName, String englishName) {
            this.code = code;
            this.displayName = displayName;
            this.englishName = englishName;
        }

        public String getCode() {
            return code;
        }

        public String getDisplayName() {
            return displayName;
        }

        public String getEnglishName() {
            return englishName;
        }
    }

    public static SupportedLanguage[] getSupportedLanguages() {
        return SupportedLanguage.values();
    }

    public static String getSavedLanguageCode(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return prefs.getString(SEL_LANGUAGE, DEFAULT_LANGUAGE);
    }

    public static void saveLanguageCode(Context context, String languageCode) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().putString(SEL_LANGUAGE, languageCode).apply();
    }

    public static SupportedLanguage getLanguage(String code) {
        for (SupportedLanguage lang : SupportedLanguage.values()) {
            if (lang.getCode().equals(code)) {
                return lang;
            }
        }

        return SupportedLanguage.ENGLISH;
    }

    public static int getSavedLanguageIndex(Context context) {
        String savedCode = getSavedLanguageCode(context);
        SupportedLanguage[] languages = getSupportedLanguages();
        for (int i = 0; i < languages.length; i++) {
            if (languages[i].getCode().equals(savedCode)) {
                return i;
            }
        }

        return 0;
    }
}
