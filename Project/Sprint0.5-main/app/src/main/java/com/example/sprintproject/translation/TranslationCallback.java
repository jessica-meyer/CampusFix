package com.example.sprintproject.translation;

import java.util.Map;

public interface TranslationCallback {
    void onSuccess(Map<String, String> translations);
    void onError(String errorMessage);
}
