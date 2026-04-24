package com.example.sprintproject.util;

import android.content.Context;
import android.content.res.Configuration;
import android.content.res.Resources;

import java.util.Locale;

public class LocaleManager {
    public static Context applyLanguage(Context context) {
        String languageCode = LanguageManager.getSavedLanguageCode(context);
        return setLocale(context, languageCode);
    }

    public static Context setLocale(Context context, String languageCode) {
        Locale locale = new Locale(languageCode);
        Locale.setDefault(locale);

        Resources resources = context.getResources();
        Configuration config = new Configuration(resources.getConfiguration());

        config.setLocale(locale);
        return context.createConfigurationContext(config);
    }
}
