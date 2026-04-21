package com.example.rubberinspection.ui;

import android.content.Intent;
import android.graphics.BitmapFactory;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.rubberinspection.R;
import com.example.rubberinspection.SupabaseManager;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.nio.file.Files;

import okhttp3.MediaType;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class DataCollectionPreviewActivity extends AppCompatActivity {

    private String imagePath;
    private Button btnGrade;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_data_collection_preview);

        ImageView imagePreview = findViewById(R.id.imagePreview);
        btnGrade = findViewById(R.id.btnGrade);

        imagePath = getIntent().getStringExtra("imagePath");
        if (imagePath != null) {
            imagePreview.setImageBitmap(BitmapFactory.decodeFile(imagePath));
        }

        btnGrade.setOnClickListener(v -> showGradeDialog());
        findViewById(R.id.btnRecapture).setOnClickListener(v -> finish());
    }

    private void showGradeDialog() {
        String[] grades = {"RSS1", "RSS2", "RSS3", "RSS4", "RSS5", "Rejected"};

        new AlertDialog.Builder(this)
                .setTitle("Select Grade")
                .setItems(grades, (dialog, which) -> showRemarksDialog(grades[which]))
                .show();
    }
    private void showRemarksDialog(String grade) {
        final android.widget.EditText input = new android.widget.EditText(this);
        input.setHint("Enter remarks");

        new AlertDialog.Builder(this)
                .setTitle("Remarks")
                .setView(input)
                .setPositiveButton("Submit", (d, w) -> {
                    String remarks = input.getText().toString().trim();
                    if (remarks.isEmpty()) {
                        remarks = "Manual Entry";
                    }
                    uploadAndSave(grade, remarks);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void uploadAndSave(String grade, String remarks) {
        btnGrade.setEnabled(false);
        Toast.makeText(this, "Uploading...", Toast.LENGTH_SHORT).show();

        new Thread(() -> {
            try {
                byte[] bytes = readImageBytes();
                String fileName = "manual_" + System.currentTimeMillis() + ".jpg";

                // ================== 1. UPLOAD IMAGE ==================
                RequestBody imageBody = RequestBody.create(
                        bytes,
                        MediaType.parse("image/jpeg")
                );

                Request uploadRequest = new Request.Builder()
                        .url(SupabaseManager.SUPABASE_URL +
                                "/storage/v1/object/training/" + fileName)
                        .addHeader("Authorization", "Bearer " + SupabaseManager.SUPABASE_SERVICE_ROLE_KEY)
                        .addHeader("apikey", SupabaseManager.SUPABASE_SERVICE_ROLE_KEY)
                        .addHeader("Content-Type", "image/jpeg")
                        .addHeader("x-upsert", "true")   // ⭐ REQUIRED
                        .post(imageBody)
                        .build();

                Response uploadResponse = SupabaseManager.client.newCall(uploadRequest).execute();
                String uploadResp = uploadResponse.body().string();

                if (!uploadResponse.isSuccessful()) {
                    throw new Exception("Image upload failed: " + uploadResp);
                }
                uploadResponse.close();

                String publicUrl = SupabaseManager.SUPABASE_URL +
                        "/storage/v1/object/public/training/" + fileName;

                // ================== 2. INSERT INTO DB ==================
                JSONObject jsonObject = new JSONObject();
                jsonObject.put("grade", grade);
                jsonObject.put("remarks", remarks);
                jsonObject.put("image_url", publicUrl);
                jsonObject.put("timestamp", System.currentTimeMillis());

                RequestBody jsonBody = RequestBody.create(
                        jsonObject.toString(),
                        MediaType.parse("application/json")
                );

                Request insertRequest = new Request.Builder()
                        .url(SupabaseManager.SUPABASE_URL + "/rest/v1/inspections")
                        .addHeader("Authorization", "Bearer " + SupabaseManager.SUPABASE_SERVICE_ROLE_KEY)
                        .addHeader("apikey", SupabaseManager.SUPABASE_SERVICE_ROLE_KEY)
                        .addHeader("Content-Type", "application/json")
                        .addHeader("Prefer", "return=representation")
                        .post(jsonBody)
                        .build();

                Response insertResponse = SupabaseManager.client.newCall(insertRequest).execute();
                String insertResp = insertResponse.body().string();

                if (!insertResponse.isSuccessful()) {
                    throw new Exception("DB insert failed: " + insertResp);
                }
                insertResponse.close();

                // ================== SUCCESS ==================
                runOnUiThread(() -> {
                    Toast.makeText(this, "Training data saved successfully!", Toast.LENGTH_LONG).show();

                    Intent i = new Intent(this, DataCollectionCameraActivity.class);
                    i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    startActivity(i);
                    finish();
                });

            } catch (Exception e) {
                runOnUiThread(() -> {
                    btnGrade.setEnabled(true);
                    Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
            }
        }).start();
    }
    private byte[] readImageBytes() throws Exception {
        File file = new File(imagePath);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            return Files.readAllBytes(file.toPath());
        } else {
            try (InputStream is = new FileInputStream(file);
                 ByteArrayOutputStream bos = new ByteArrayOutputStream()) {
                byte[] buffer = new byte[1024];
                int len;
                while ((len = is.read(buffer)) != -1) {
                    bos.write(buffer, 0, len);
                }
                return bos.toByteArray();
            }
        }
    }
}
