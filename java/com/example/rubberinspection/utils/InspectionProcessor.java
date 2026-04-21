package com.example.rubberinspection.utils;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.util.Log; // Added for debugging
import com.example.rubberinspection.analysis.AnalysisService;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.label.ImageLabel;
import com.google.mlkit.vision.label.ImageLabeling;
import com.google.mlkit.vision.label.defaults.ImageLabelerOptions;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.latin.TextRecognizerOptions;
import org.json.JSONObject;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

public class InspectionProcessor {

    public interface AnalysisCallback {
        void onComplete(JSONObject result);
        void onError(Exception e);
    }

    public static void uploadAndAnalyze(Context context, String imageUriStr, String notes, AnalysisCallback callback) {
        new Thread(() -> {
            try {
                Uri uri = Uri.parse(imageUriStr);
                InputStream is = context.getContentResolver().openInputStream(uri);
                Bitmap bitmap = BitmapFactory.decodeStream(is);
                InputImage inputImage = InputImage.fromBitmap(bitmap, 0);

                // 1. Run OCR
                TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
                        .process(inputImage)
                        .addOnSuccessListener(textResult -> {
                            String ocrText = textResult.getText();

                            // 2. Run Image Labeler
                            // threshold at 0.3 captures specific objects like bottles/cups even if not perfectly clear
                            ImageLabeling.getClient(new ImageLabelerOptions.Builder()
                                            .setConfidenceThreshold(0.3f)
                                            .build())
                                    .process(inputImage)
                                    .addOnSuccessListener(labels -> {
                                        List<String> labelList = new ArrayList<>();
                                        for (ImageLabel label : labels) {
                                            labelList.add(label.getText());
                                            Log.d("InspectionML", "Found label: " + label.getText());
                                        }
                                        String visualDescription = String.join(", ", labelList);

                                        // 3. AI Analysis
                                        new Thread(() -> {
                                            try {
                                                JSONObject result = AnalysisService.analyzeInspection(notes, visualDescription, ocrText);
                                                callback.onComplete(result);
                                            } catch (Exception e) {
                                                callback.onError(e);
                                            }
                                        }).start();
                                    })
                                    .addOnFailureListener(callback::onError);
                        })
                        .addOnFailureListener(callback::onError);

            } catch (Exception e) {
                callback.onError(e);
            }
        }).start();
    }
}