package com.example.sprintproject.translation;

public interface TranslationCallback {
    void onSuccess(String translatedText);
    void onError(String errorMessage);
}
