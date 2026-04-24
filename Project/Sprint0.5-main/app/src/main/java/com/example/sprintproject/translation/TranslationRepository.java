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
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class TranslationRepository {
    private static final String BASE_URL = "https://generativelanguage.googleapis.com/";
    private static final String MODEL = "gemini-2.5-flash";
    private static final String TAG = "TranslationRepository";
    private static final String PROMPT_TEMPLATE = "Translate the following text to %s. "
                                                + "Return ONLY the translated text with no "
                                                + "explanations, quotes, or additional formatting. "
                                                + "Preserve the original meaning and tone.\n\n"
                                                + "Text: %s";

    private static TranslationRepository translationRepositoryInstance;
    private final GeminiService geminiService;
    private final Map<String, String> translationCache = new HashMap<>();

    private TranslationRepository() {
        // For Debugging -- Delete
        HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
        logging.setLevel(HttpLoggingInterceptor.Level.BODY);
        // -------  Delete --------

        OkHttpClient client = new OkHttpClient.Builder()
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(15, TimeUnit.SECONDS)
                .addInterceptor(logging)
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

    public void translate(String originalText, Context context, TranslationCallback callback) {
        if (originalText == null || originalText.trim().isEmpty()) {
            callback.onError("Empty text");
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

        String cacheKey = originalText + "|||" + langCode;
        if (translationCache.containsKey(cacheKey)) {
            callback.onSuccess(translationCache.get(cacheKey));
            return;
        }

        String fullPrompt = String.format(PROMPT_TEMPLATE, targetLanguage, originalText);
        GeminiRequest request = new GeminiRequest(fullPrompt);

        callAPI(request, apiKey, cacheKey, callback);
    }

    private void callAPI(GeminiRequest request, String apiKey,
                         String cacheKey, TranslationCallback callback) {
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

                GeminiResponse body = response.body();
                String translated = extractTranslatedText(body);

                if (translated == null) {
                    callback.onError("Empty translation response");
                    return;
                }

                translationCache.put(cacheKey, translated);
                callback.onSuccess(translated);
            }

            @Override
            public void onFailure(Call<GeminiResponse> call, Throwable t) {
                String errorMsg = "Network error: " + t.getMessage();
                Log.e(TAG, errorMsg, t);
                callback.onError(errorMsg);
            }
        });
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
