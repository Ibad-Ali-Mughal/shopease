package com.shopease.app.ui.auth;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.shopease.app.R;
import com.shopease.app.ShopEaseApp;
import com.shopease.app.util.Callback;
import com.shopease.app.util.Validator;

public class ForgotPasswordActivity extends AppCompatActivity {
    private TextInputEditText etEmail;
    private MaterialButton btnReset;
    private View progress;

    @Override protected void onCreate(Bundle s) {
        super.onCreate(s);
        setContentView(R.layout.activity_forgot_password);
        etEmail = findViewById(R.id.etEmail);
        btnReset = findViewById(R.id.btnReset);
        progress = findViewById(R.id.progress);
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        btnReset.setOnClickListener(v -> reset());
    }

    private void reset() {
        String email = etEmail.getText() == null ? "" : etEmail.getText().toString().trim();
        if (!Validator.isEmail(email)) { etEmail.setError("Enter a valid email"); return; }
        progress.setVisibility(View.VISIBLE); btnReset.setEnabled(false);
        ShopEaseApp.get().auth().forgotPassword(email, new Callback<Boolean>() {
            @Override public void onSuccess(Boolean result) {
                progress.setVisibility(View.GONE); btnReset.setEnabled(true);
                Toast.makeText(ForgotPasswordActivity.this,
                        "Password reset link sent to your email.", Toast.LENGTH_LONG).show();
                finish();
            }
            @Override public void onError(String message) {
                progress.setVisibility(View.GONE); btnReset.setEnabled(true);
                Toast.makeText(ForgotPasswordActivity.this, message, Toast.LENGTH_LONG).show();
            }
        });
    }
}
