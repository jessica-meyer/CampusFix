package com.example.sprintproject.util;

import android.content.Context;
import android.content.res.Configuration;

import com.example.sprintproject.R;
import com.example.sprintproject.model.UpdateModel;

import java.util.Locale;

public class LanguageHelper {
    public static String getTranslatedStatus(Context context, String englishStatus) {
        return mapFromEnglishArray(context, englishStatus, R.array.issueStatus);
    }

    public static String getTranslatedPriority(Context context, String englishPriority) {
        return mapFromEnglishArray(context, englishPriority, R.array.issuePriorities);
    }

    public static String getTranslatedCategory(Context context, String englishCategory) {
        return mapFromEnglishArray(context, englishCategory, R.array.issueCategories);
    }

    public static String getEnglishValueByPos(Context context, int arrayResId, int position) {
        String[] englishArray = getEnglishArray(context, arrayResId);
        if (position < 0 || position >= englishArray.length) {
            return "";
        }
        return englishArray[position];
    }

    public static String getTranslatedUpdateType(Context context, UpdateModel.UpdateType type) {
        if (type == null) {
            return "";
        }

        switch (type) {
            case COMMENT:
                return context.getString(R.string.update_type_comment);
            case STAFF_NOTE:
                return context.getString(R.string.update_type_staff_note);
            case STATUS_CHANGE:
                return context.getString(R.string.update_type_status_change);
            default:
                return type.toString();
        }
    }

    private static String mapFromEnglishArray(Context context,
                                              String englishValue, int arrayResId) {
        if (englishValue == null) {
            return "";
        }

        String[] englishArray = getEnglishArray(context, arrayResId);
        String[] currentArray = context.getResources().getStringArray(arrayResId);

        for (int i = 0; i < englishArray.length; i++) {
            if (englishArray[i].equals(englishValue)) {
                if (i < currentArray.length) {
                    return currentArray[i];
                }
            }
        }
        return englishValue;
    }

    private static String[] getEnglishArray(Context context, int arrayResId) {
        Configuration config = new Configuration(context.getResources().getConfiguration());
        config.setLocale(Locale.ENGLISH);
        Context englishContext = context.createConfigurationContext(config);

        return englishContext.getResources().getStringArray(arrayResId);
    }
}
