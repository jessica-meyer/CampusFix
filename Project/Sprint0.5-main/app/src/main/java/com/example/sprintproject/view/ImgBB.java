package com.example.sprintproject.view;

import android.content.Context;
import android.net.Uri;
import android.util.Base64;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

public class ImgBB {
    private static final String API_KEY = "c59674270260b330a39dbdfe8fe6016f";
    private static final String UPLOAD_URL = "https://api.imgbb.com/1/upload";

    public static void uploadImage(Context context, Uri imageUri, UploadCallback callback) {
        try {
            InputStream inputStream = context.getContentResolver().openInputStream(imageUri);
            byte[] imageBytes = new byte[inputStream.available()];
            inputStream.read(imageBytes);
            inputStream.close();

            String base64Image = Base64.encodeToString(imageBytes, Base64.DEFAULT);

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
                    error -> {
                        callback.onFailure("Upload failed: " + error.getMessage());
                    }
            ) {
                @Override
                protected Map<String, String> getParams() {
                    Map<String, String> params = new HashMap<>();
                    params.put("key", API_KEY);
                    params.put("image", base64Image);
                    return params;
                }
            };

            Volley.newRequestQueue(context).add(request);
        } catch (IOException e) {
            callback.onFailure("Failed to read image: " + e.getMessage());
        }
    }

    public interface UploadCallback {
        void onSuccess(String imageUrl);
        void onFailure(String error);
    }
}
