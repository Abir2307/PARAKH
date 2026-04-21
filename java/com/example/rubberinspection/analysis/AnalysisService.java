package com.example.rubberinspection.analysis;

import org.json.JSONArray;
import org.json.JSONObject;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import java.util.concurrent.TimeUnit;

public class AnalysisService {

    private static final String API_KEY = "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";
    private static final String ENDPOINT = "https://openrouter.ai/api/v1/chat/completions";
    private static final MediaType JSON = MediaType.parse("application/json");

    // 1. ADD THIS INTERFACE
    public interface Callback {
        void onResult(JSONObject result);
    }

    // 2. ADD THIS ASYNCHRONOUS METHOD
    public static void analyzeInspection(String imageUrl, Callback callback) {
        new Thread(() -> {
            try {
                JSONObject result = analyzeInspection("N/A", "Image at: " + imageUrl, "N/A");
                callback.onResult(result);
            } catch (Exception e) {
                callback.onResult(createErrorResponse(e.getMessage()));
            }
        }).start();
    }

    public static JSONObject analyzeInspection(String notes, String visualDescription, String ocrText) throws Exception {
        String prompt =
                "INSTRUCTION: You are a professional Natural Rubber Auditor. Analyze the scan data.\n\n" +
                        "PHASE 1: OBJECT VERIFICATION\n" +
                        "The following labels/data were detected: [" + visualDescription + "].\n" +
                        "- If labels explicitly include 'Bottle', 'Cup', 'Drink', 'Person', 'Mobile phone', or 'Electronics', set grade to 'Rejected'.\n" +
                        "- IMPORTANT: Labels like 'Wood', 'Textile', 'Brown', 'Wall', or 'Rectangle' often indicate a Rubber Sheet in this context. DO NOT reject these.\n\n" +
                        "PHASE 2: RSS GRADING\n" +
                        "- Identify the grade (RSS1 to RSS5) based on the visual clues provided.\n" +
                        "- RSS1/2: Amber, translucent, very clean.\n" +
                        "- RSS3: Brownish, slight specks.\n" +
                        "- RSS4/5: Dark brown, opaque, visible mold, or bark particles. (Assume RSS4 if dark and textured).\n\n" +
                        "OUTPUT ONLY VALID JSON:\n" +
                        "{\n" +
                        "  \"grade\": \"RSS1 | RSS2 | RSS3 | RSS4 | RSS5 | Rejected\",\n" +
                        "  \"color\": \"\",\n" +
                        "  \"texture\": \"\",\n" +
                        "  \"defect\": \"\",\n" +
                        "  \"reason\": \"Identify the object first (e.g. 'Rubber Sheet' or 'Water Bottle'), then justify the grade/rejection.\"\n" +
                        "}";

        JSONObject payload = new JSONObject();
        payload.put("model", "mistralai/mistral-7b-instruct:free");

        JSONArray messages = new JSONArray();
        JSONObject message = new JSONObject();
        message.put("role", "user");
        message.put("content", prompt);
        messages.put(message);
        payload.put("messages", messages);

        OkHttpClient client = new OkHttpClient.Builder()
                .connectTimeout(45, TimeUnit.SECONDS)
                .readTimeout(45, TimeUnit.SECONDS)
                .build();

        Request request = new Request.Builder()
                .url(ENDPOINT)
                .addHeader("Authorization", "Bearer " + API_KEY)
                .post(RequestBody.create(payload.toString(), JSON))
                .build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) throw new Exception("API Error: " + response.code());

            String rawResponse = response.body().string();
            JSONObject root = new JSONObject(rawResponse);
            String content = root.getJSONArray("choices").getJSONObject(0).getJSONObject("message").getString("content").trim();

            int start = content.indexOf("{");
            int end = content.lastIndexOf("}") + 1;
            if (start != -1 && end != -1) {
                return new JSONObject(content.substring(start, end));
            } else {
                throw new Exception("Malformed AI response");
            }
        } catch (Exception e) {
            return createErrorResponse(e.getMessage());
        }
    }

    private static JSONObject createErrorResponse(String error) {
        JSONObject fallback = new JSONObject();
        try {
            fallback.put("grade", "Rejected");
            fallback.put("color", "Unknown");
            fallback.put("texture", "Unknown");
            fallback.put("defect", "N/A");
            fallback.put("reason", "Error: " + error);
        } catch (Exception ignored) {}
        return fallback;
    }
}