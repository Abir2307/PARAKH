package com.example.rubberinspection.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.rubberinspection.R;
import com.example.rubberinspection.auth.AttemptManager;
import com.example.rubberinspection.auth.PinManager;

public class PinActivity extends AppCompatActivity {

    EditText pinInput, secretInput;
    Button btnSubmit, btnForgotPin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pin);

        pinInput = findViewById(R.id.pinInput);
        secretInput = findViewById(R.id.secretInput);
        btnSubmit = findViewById(R.id.btnSubmit);
        btnForgotPin = findViewById(R.id.btnForgotPin);

        // Show secret input only if PIN is not yet set (first-time registration)
        secretInput.setVisibility(PinManager.isPinSet(this) ? EditText.GONE : EditText.VISIBLE);

        btnSubmit.setOnClickListener(v -> {
            String pin = pinInput.getText().toString();
            String secret = secretInput.getText().toString();

            if (pin.length() < 4) {
                Toast.makeText(this, "PIN must be 4 digits", Toast.LENGTH_SHORT).show();
                return;
            }

            if (AttemptManager.isLocked(this)) {
                startActivity(new Intent(this, LockActivity.class));
                finish();
                return;
            }

            // First-time PIN setup
            if (!PinManager.isPinSet(this)) {
                if (secret.isEmpty()) {
                    Toast.makeText(this, "Secret code required for first setup", Toast.LENGTH_SHORT).show();
                    return;
                }
                PinManager.savePin(this, pin);
                PinManager.saveSecret(this, secret);
                Toast.makeText(this, "PIN and secret code set successfully", Toast.LENGTH_SHORT).show();
                goToLogin();
            } else {
                // Normal login (only PIN)
                if (PinManager.verifyPin(this, pin)) {
                    AttemptManager.reset(this);
                    goToLogin();
                } else {
                    AttemptManager.registerFailure(this);
                    Toast.makeText(this, "Wrong PIN", Toast.LENGTH_SHORT).show();
                }
            }
        });

        btnForgotPin.setOnClickListener(v -> {
            startActivity(new Intent(this, ResetPinActivity.class));
        });
    }

    private void goToLogin() {
        startActivity(new Intent(this, LoginActivity.class));
        finish();
    }
}
