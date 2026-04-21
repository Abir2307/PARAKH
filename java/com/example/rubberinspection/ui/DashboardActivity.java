package com.example.rubberinspection.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.example.rubberinspection.R;
import com.example.rubberinspection.data.AppDatabase;
import com.google.firebase.auth.FirebaseAuth;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class DashboardActivity extends AppCompatActivity {

    private FirebaseAuth auth;
    private AppDatabase db;
    private ExecutorService dbExecutor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        auth = FirebaseAuth.getInstance();
        db = AppDatabase.getInstance(getApplicationContext());
        dbExecutor = Executors.newSingleThreadExecutor();

        CardView cardCapture = findViewById(R.id.cardCapture);
        CardView cardReports = findViewById(R.id.cardReports);
        CardView cardDataCollection = findViewById(R.id.cardDataCollection);
        Button btnLogout = findViewById(R.id.btnLogout);

        cardCapture.setOnClickListener(v ->
                startActivity(new Intent(this, CaptureImageActivity.class))
        );

        cardReports.setOnClickListener(v ->
                startActivity(new Intent(this, ReportsActivity.class))
        );

        cardDataCollection.setOnClickListener(v -> {
            Intent intent = new Intent(this, DataCollectionCameraActivity.class);
            startActivity(intent);
        });

        findViewById(R.id.btnAbout).setOnClickListener(v ->
                new AlertDialog.Builder(this)
                        .setTitle("About Us")
                        .setMessage("Rubber Inspection App v1.0\nDeveloped at CDAC Kolkata")
                        .setPositiveButton("OK", null)
                        .show()
        );

        findViewById(R.id.btnAccount).setOnClickListener(v ->
                startActivity(new Intent(this, AccountActivity.class))
        );

        btnLogout.setOnClickListener(v -> logoutUser());
    }

    private void logoutUser() {
        if (auth != null) auth.signOut();
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (dbExecutor != null) {
            dbExecutor.shutdown();
        }
    }
}