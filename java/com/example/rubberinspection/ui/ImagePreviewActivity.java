package com.example.rubberinspection.ui;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;

import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.*;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.text.Layout;
import android.text.StaticLayout;
import android.text.TextPaint;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import com.example.rubberinspection.R;
import com.example.rubberinspection.analysis.AnalysisService;

import com.example.rubberinspection.SupabaseManager;

import okhttp3.MediaType;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;


import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;

public class ImagePreviewActivity extends AppCompatActivity {

    private Uri imageUri;
    private Button analysisButton;
    private boolean isAnalyzing = false;

    private static final String PREFS_NAME = "ReportPrefs";
    private static final String KEY_COMPANY = "last_company";
    private static final String KEY_LOCATION = "last_location";

    private String companyName = "";
    private String locationInfo = "";
    private String grade, color, texture, defect, reason;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_image_preview);

        ImageView imageView = findViewById(R.id.image_preview);
        Button recaptureButton = findViewById(R.id.recapture_button);
        analysisButton = findViewById(R.id.analysis_button);

        String uriString = getIntent().getStringExtra("imageUri");
        if (uriString != null) {
            imageUri = Uri.parse(uriString);
            imageView.setImageURI(imageUri);
        }

        recaptureButton.setOnClickListener(v -> {
            startActivity(new Intent(this, CaptureImageActivity.class));
            finish();
        });

        analysisButton.setOnClickListener(v -> showReportInfoDialog());

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                startActivity(new Intent(ImagePreviewActivity.this, DashboardActivity.class));
                finish();
            }
        });
    }

    private void showReportInfoDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Enter Industry Details");

        View viewInflated = LayoutInflater.from(this).inflate(R.layout.dialog_report_info, null);
        final EditText inputCompany = viewInflated.findViewById(R.id.etCompanyName);
        final EditText inputLocation = viewInflated.findViewById(R.id.etLocation);

        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        inputCompany.setText(prefs.getString(KEY_COMPANY, ""));
        inputLocation.setText(prefs.getString(KEY_LOCATION, ""));

        builder.setView(viewInflated);

        builder.setPositiveButton("Analyze", (dialog, which) -> {
            companyName = inputCompany.getText().toString().trim();
            locationInfo = inputLocation.getText().toString().trim();

            if (companyName.isEmpty() || locationInfo.isEmpty()) {
                Toast.makeText(this, "Both fields are required", Toast.LENGTH_SHORT).show();
            } else {
                prefs.edit().putString(KEY_COMPANY, companyName).putString(KEY_LOCATION, locationInfo).apply();
                analyzeAndGenerate();
            }
        });
        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.cancel());
        builder.show();
    }

    private void analyzeAndGenerate() {
        if (isAnalyzing) return;
        isAnalyzing = true;
        analysisButton.setEnabled(false);

        new Thread(() -> {
            try {
                // Read image bytes
                InputStream is = getContentResolver().openInputStream(imageUri);
                ByteArrayOutputStream bos = new ByteArrayOutputStream();
                byte[] buffer = new byte[1024];
                int len;
                while (is != null && (len = is.read(buffer)) != -1) {
                    bos.write(buffer, 0, len);
                }
                byte[] bytes = bos.toByteArray();
                if (is != null) is.close();

                String fileName = "analysis_" + System.currentTimeMillis() + ".jpg";

                // Upload to analysis bucket
                RequestBody imageBody = RequestBody.create(
                        bytes,
                        MediaType.parse("image/jpeg")
                );

                Request uploadRequest = new Request.Builder()
                        .url(SupabaseManager.SUPABASE_URL +
                                "/storage/v1/object/testing/" + fileName)
                        .addHeader("Authorization", "Bearer " + SupabaseManager.SUPABASE_KEY)
                        .addHeader("apikey", SupabaseManager.SUPABASE_KEY)
                        .addHeader("Content-Type", "image/jpeg")
                        .post(imageBody)
                        .build();

                Response uploadResponse = SupabaseManager.client.newCall(uploadRequest).execute();
                if (!uploadResponse.isSuccessful()) {
                    throw new Exception(uploadResponse.message());
                }
                uploadResponse.close();

                String publicUrl = SupabaseManager.SUPABASE_URL +
                        "/storage/v1/object/public/testing/" + fileName;

                // Call AI
                AnalysisService.analyzeInspection(publicUrl, result -> {

                    grade = result.optString("grade", "Unknown");
                    color = result.optString("color", "N/A");
                    texture = result.optString("texture", "N/A");
                    defect = result.optString("defect", "N/A");
                    reason = result.optString("reason", "N/A");

                    // Save to testing_results table
                    saveTestingResult(publicUrl);

                    runOnUiThread(this::generatePdfReport);
                });

            } catch (Exception e) {
                runOnUiThread(() -> {
                    Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    resetState();
                });
            }
        }).start();
    }

    private void saveTestingResult(String imageUrl) {
        try {
            org.json.JSONObject jsonObject = new org.json.JSONObject();
            jsonObject.put("image_url", imageUrl);
            jsonObject.put("grade", grade);
            jsonObject.put("color", color);
            jsonObject.put("texture", texture);
            jsonObject.put("defect", defect);
            jsonObject.put("reason", reason);
            jsonObject.put("timestamp", System.currentTimeMillis());

            RequestBody jsonBody = RequestBody.create(
                    jsonObject.toString(),
                    MediaType.parse("application/json")
            );

            Request request = new Request.Builder()
                    .url(SupabaseManager.SUPABASE_URL + "/rest/v1/testing_results")
                    .addHeader("Authorization", "Bearer " + SupabaseManager.SUPABASE_KEY)
                    .addHeader("apikey", SupabaseManager.SUPABASE_KEY)
                    .addHeader("Content-Type", "application/json")
                    .addHeader("Prefer", "return=minimal")
                    .post(jsonBody)
                    .build();

            Response response = SupabaseManager.client.newCall(request).execute();
            response.close();

        } catch (Exception ignored) {}
    }

    private void generatePdfReport() {
        PdfDocument pdf = new PdfDocument();
        PdfDocument.Page page = pdf.startPage(new PdfDocument.PageInfo.Builder(595, 842, 1).create());
        Canvas canvas = page.getCanvas();

        Paint headerPaint = new Paint();
        Paint linePaint = new Paint();
        TextPaint textPaint = new TextPaint();

        int left = 40;
        int width = canvas.getWidth() - 80;
        int y = 40;

        try {
            Bitmap cdac = BitmapFactory.decodeResource(getResources(), R.drawable.cdac);
            Bitmap rb = BitmapFactory.decodeResource(getResources(), R.drawable.rubberboard);
            canvas.drawBitmap(Bitmap.createScaledBitmap(cdac, 80, 80, false), 40, y, null);
            canvas.drawBitmap(Bitmap.createScaledBitmap(rb, 80, 80, false), canvas.getWidth() - 120, y, null);
        } catch (Exception ignored) {}

        headerPaint.setTextSize(12);
        headerPaint.setFakeBoldText(true);
        canvas.drawText("C-DAC Kolkata", 150, y + 30, headerPaint);
        headerPaint.setFakeBoldText(false);
        canvas.drawText("www.cdac.in", 150, y + 50, headerPaint);

        y += 110;
        headerPaint.setTextSize(20);
        headerPaint.setFakeBoldText(true);
        headerPaint.setTextAlign(Paint.Align.CENTER);
        canvas.drawText("Rubber Sheet Inspection Report", canvas.getWidth() / 2.0f, y, headerPaint);

        y += 30;
        linePaint.setColor(Color.BLUE);
        linePaint.setStrokeWidth(2);
        canvas.drawLine(20, y, canvas.getWidth() - 20, y, linePaint);

        y += 25;
        textPaint.setTextSize(14);
        textPaint.setFakeBoldText(true);
        textPaint.setColor(Color.BLACK);
        canvas.drawText("Industry: " + companyName, left, y, textPaint);
        y += 20;
        canvas.drawText("Location: " + locationInfo, left, y, textPaint);

        y += 35;
        textPaint.setFakeBoldText(false);
        y = drawWrappedText(canvas, textPaint, "Grade: " + grade, left, y, width);
        y = drawWrappedText(canvas, textPaint, "Color: " + color, left, y, width);
        y = drawWrappedText(canvas, textPaint, "Texture: " + texture, left, y, width);
        y = drawWrappedText(canvas, textPaint, "Defect: " + defect, left, y, width);
        y = drawWrappedText(canvas, textPaint, "Reason: " + reason, left, y, width);

        y += 20;
        try {
            InputStream is = getContentResolver().openInputStream(imageUri);
            Bitmap bmp = BitmapFactory.decodeStream(is);
            if (bmp != null) {
                Bitmap scaled = Bitmap.createScaledBitmap(bmp, width, 350, true);
                canvas.drawBitmap(scaled, left, y, null);
            }
            if (is != null) is.close();
        } catch (Exception ignored) {}

        pdf.finishPage(page);
        saveAndOpenPdf(pdf);
        resetState();
    }

    private int drawWrappedText(Canvas canvas, TextPaint paint, String text, int x, int y, int width) {
        StaticLayout layout;
        layout = StaticLayout.Builder.obtain(text, 0, text.length(), paint, width)
                .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                .setLineSpacing(6, 1)
                .build();
        canvas.save();
        canvas.translate(x, y);
        layout.draw(canvas);
        canvas.restore();
        return y + layout.getHeight() + 12;
    }

    private void saveAndOpenPdf(PdfDocument pdf) {
        try {
            String name = "RubberReport_" + System.currentTimeMillis() + ".pdf";
            Uri uri;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ContentValues values = new ContentValues();
                values.put(MediaStore.MediaColumns.DISPLAY_NAME, name);
                values.put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf");
                values.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);
                uri = getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
                if (uri != null) {
                    OutputStream os = getContentResolver().openOutputStream(uri);
                    if (os != null) {
                        pdf.writeTo(os);
                        os.close();
                    }
                }
            } else {
                File file = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), name);
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    pdf.writeTo(Files.newOutputStream(file.toPath()));
                }
                uri = FileProvider.getUriForFile(this, getPackageName() + ".provider", file);
            }
            pdf.close();
            if (uri != null) {
                Intent i = new Intent(Intent.ACTION_VIEW);
                i.setDataAndType(uri, "application/pdf");
                i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                startActivity(i);
            }
        } catch (Exception e) {
            Toast.makeText(this, "PDF generation failed", Toast.LENGTH_LONG).show();
        }
    }

    private void resetState() {
        isAnalyzing = false;
        runOnUiThread(() -> analysisButton.setEnabled(true));}

}