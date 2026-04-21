package com.example.rubberinspection.ui;

import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.example.rubberinspection.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import android.content.Intent;
import android.widget.Button;

public class AccountActivity extends AppCompatActivity {

    private TextView tvName, tvEmail;
    private Button btnEditAccount;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_account);

        tvName = findViewById(R.id.tvName);
        tvEmail = findViewById(R.id.tvEmail);
        btnEditAccount = findViewById(R.id.btnEditAccount);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        FirebaseUser user = mAuth.getCurrentUser();
        if (user != null) {
            String uid = user.getUid();
            db.collection("users").document(uid).get()
                    .addOnSuccessListener(doc -> {
                        if (doc.exists()) {
                            tvName.setText(doc.getString("name"));
                            tvEmail.setText(doc.getString("email"));
                        }
                    });
        }

        btnEditAccount.setOnClickListener(v -> {
            Intent intent = new Intent(
                    AccountActivity.this,
                    ForgotPasswordActivity.class
            );
            startActivity(intent);
        });
    }
}
