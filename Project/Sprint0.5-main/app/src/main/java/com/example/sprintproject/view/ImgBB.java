package com.example.sprintproject.view;

import android.content.Context;
import android.net.Uri;
import android.util.Base64;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.example.sprintproject.BuildConfig;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

public class ImgBB {
    private static final String API_KEY = BuildConfig.IMGBB_API_KEY;
    private static final String UPLOAD_URL = "https://api.imgbb.com/1/upload";
    private static final int BUFFER_SIZE = 4096;

    public static void uploadImage(Context context, Uri imageUri, UploadCallback callback) {
        String base64Image;

        try (InputStream inputStream = context.getContentResolver().openInputStream(imageUri);
             ByteArrayOutputStream byteBuffer = new ByteArrayOutputStream()) {
            if (inputStream == null) {
                callback.onFailure("inputStream is null");
                return;
            }

            byte[] buffer = new byte[BUFFER_SIZE];
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                byteBuffer.write(buffer, 0, bytesRead);
            }

            base64Image = Base64.encodeToString(byteBuffer.toByteArray(), Base64.NO_WRAP);
        } catch (IOException e) {
            callback.onFailure("Failed to read image: " + e.getMessage());
            return;
        }

        final String finalBase64Image = base64Image;

        StringRequest request = new StringRequest(Request.Method.POST, UPLOAD_URL,
                response -> {
                    try {
                        JSONObject json = new JSONObject(response);
                        String url = json.getJSONObject("data").getString("url");
                        callback.onSuccess(url);
                    } catch (JSONException e) {
                        callback.onFailure("Failed to parse response");
                    }
                },
                error -> callback.onFailure("Upload failed: " + error.getMessage())
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("key", API_KEY);
                params.put("image", finalBase64Image);
                return params;
            }
        };

        Volley.newRequestQueue(context).add(request);
    }

    public interface UploadCallback {
        void onSuccess(String imageUrl);
        void onFailure(String error);
    }
}
