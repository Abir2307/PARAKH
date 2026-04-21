package com.example.rubberinspection.ui;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.rubberinspection.R;
import com.example.rubberinspection.auth.PinManager;

public class ResetPinActivity extends AppCompatActivity {

    EditText secretInput, newPinInput;
    Button btnReset;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reset_pin);

        secretInput = findViewById(R.id.secretInput);
        newPinInput = findViewById(R.id.newPinInput);
        btnReset = findViewById(R.id.btnReset);

        btnReset.setOnClickListener(v -> {
            String secret = secretInput.getText().toString();
            String newPin = newPinInput.getText().toString();

            if (newPin.length() < 4) {
                Toast.makeText(this, "PIN must be 4 digits", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!PinManager.verifySecret(this, secret)) {
                Toast.makeText(this, "Wrong secret code", Toast.LENGTH_SHORT).show();
                return;
            }

            PinManager.savePin(this, newPin);
            Toast.makeText(this, "PIN reset successfully", Toast.LENGTH_SHORT).show();
            finish(); // go back to PIN entry
        });
    }
}
