package com.example.sprintproject.translation;

import android.content.Context;
import android.util.Log;

import com.example.sprintproject.BuildConfig;
import com.example.sprintproject.util.LanguageManager;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class TranslationRepository {
    private static final String BASE_URL = "https://generativelanguage.googleapis.com/";
    private static final String MODEL = "gemini-2.5-flash";
    private static final String TAG = "TranslationRepository";
    private static final String PROMPT_TEMPLATE =
                    "Translate each of the following texts to %s. "
                    + "Each text is enclosed between markers like ###N### where N is a number. "
                    + "Return the translations using the EXACT same markers in the same order. "
                    + "Return ONLY the translations with their markers, no explanations. "
                    + "Preserve the original meaning and tone. "
                    + "If a text seems untranslatable (single character, abbreviation), "
                    + "return it as-is.\n\n"
                    + "%s";

    private static TranslationRepository translationRepositoryInstance;
    private final GeminiService geminiService;

    private TranslationRepository() {
        OkHttpClient client = new OkHttpClient.Builder()
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(15, TimeUnit.SECONDS)
                .build();

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        geminiService = retrofit.create(GeminiService.class);
    }

    public static synchronized TranslationRepository getInstance() {
        if (translationRepositoryInstance == null) {
            synchronized (TranslationRepository.class) {
                if (translationRepositoryInstance == null) {
                    translationRepositoryInstance = new TranslationRepository();
                }
            }
        }
        return translationRepositoryInstance;
    }

    public void translate(List<Map.Entry<String, String>> items, Context context,
                          TranslationCallback callback) {
        if (items == null || items.isEmpty()) {
            callback.onError("Empty items");
            return;
        }

        String apiKey = BuildConfig.GEMINI_API_KEY;
        if (apiKey == null || apiKey.isEmpty()) {
            callback.onError("API key not configured");
            return;
        }

        String langCode = LanguageManager.getSavedLanguageCode(context);
        LanguageManager.SupportedLanguage lang = LanguageManager.getLanguage(langCode);
        String targetLanguage = lang.getEnglishName();

        StringBuilder body = new StringBuilder();
        for (int i = 0; i < items.size(); i++) {
            body.append("###").append(i + 1).append("###\n");
            body.append(items.get(i).getValue()).append("\n");
        }

        String fullPrompt = String.format(PROMPT_TEMPLATE, targetLanguage, body.toString());
        GeminiRequest request = new GeminiRequest(fullPrompt);

        Call<GeminiResponse> call = geminiService.generateContent(MODEL, apiKey, request);
        call.enqueue(new Callback<GeminiResponse>() {
            @Override
            public void onResponse(Call<GeminiResponse> call, Response<GeminiResponse> response) {
                if (!response.isSuccessful()) {
                    String errorMsg = "Translation failed: HTTP " + response.code();
                    Log.e(TAG, errorMsg);
                    callback.onError(errorMsg);
                    return;
                }

                String fullText = extractTranslatedText(response.body());
                if (fullText == null) {
                    callback.onError("Empty response");
                    return;
                }

                Map<String, String> results = parseResponse(fullText, items);
                callback.onSuccess(results);
            }

            @Override
            public void onFailure(Call<GeminiResponse> call, Throwable t) {
                String errorMsg = "Network error: " + t.getMessage();
                Log.e(TAG, errorMsg, t);
                callback.onError(errorMsg);
            }
        });
    }

    private Map<String, String> parseResponse(String responseText,
                                              List<Map.Entry<String, String>> items) {
        Map<String, String> results = new HashMap<>();
        String[] parts = responseText.split("###\\d+###");

        for (int i = 0; i < items.size(); i++) {
            Map.Entry<String, String> item = items.get(i);
            String key = item.getKey();
            String original = item.getValue();

            int partIndex = i + 1;
            if (partIndex < parts.length) {
                String translated = parts[partIndex].trim();
                if (!translated.isEmpty()) {
                    results.put(key, translated);
                }
            } else {
                results.put(key, original);
            }
        }

        return results;
    }

    private String extractTranslatedText(GeminiResponse response) {
        if (response == null) {
            return null;
        }
        List<GeminiResponse.Candidate> candidates = response.getCandidates();
        if (candidates == null || candidates.isEmpty()) {
            return null;
        }
        GeminiResponse.Content content = candidates.get(0).getContent();
        if (content == null) {
            return null;
        }
        List<GeminiResponse.Part> parts = content.getParts();
        if (parts == null || parts.isEmpty()) {
            return null;
        }
        String text = parts.get(0).getText();
        if (text == null || text.trim().isEmpty()) {
            return null;
        }
        return text.trim();
    }
}
