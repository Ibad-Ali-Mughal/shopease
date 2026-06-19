package com.shopease.app.ui.admin;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.shopease.app.R;
import com.shopease.app.ShopEaseApp;
import com.shopease.app.model.User;
import com.shopease.app.util.Callback;
import com.shopease.app.util.Constants;
import com.shopease.app.util.Validator;

/** Separate admin login that verifies the profile role == admin. */
public class AdminLoginActivity extends AppCompatActivity {
    private TextInputEditText etEmail, etPassword;
    private MaterialButton btnLogin;
    private View progress;

    @Override protected void onCreate(Bundle s) {
        super.onCreate(s);
        setContentView(R.layout.activity_admin_login);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        progress = findViewById(R.id.progress);
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        btnLogin.setOnClickListener(v -> login());
    }

    private void login() {
        String email = text(etEmail), pass = text(etPassword);
        if (!Validator.isEmail(email)) { etEmail.setError("Enter a valid email"); return; }
        if (!Validator.isValidPassword(pass)) { etPassword.setError("Min 6 characters"); return; }
        progress.setVisibility(View.VISIBLE); btnLogin.setEnabled(false);
        ShopEaseApp.get().auth().loginWithRole(email, pass, Constants.ROLE_ADMIN, new Callback<User>() {
            @Override public void onSuccess(User u) {
                progress.setVisibility(View.GONE); btnLogin.setEnabled(true);
                startActivity(new Intent(AdminLoginActivity.this, AdminDashboardActivity.class));
                finishAffinity();
            }
            @Override public void onError(String message) {
                progress.setVisibility(View.GONE); btnLogin.setEnabled(true);
                Toast.makeText(AdminLoginActivity.this, message, Toast.LENGTH_LONG).show();
            }
        });
    }

    private String text(TextInputEditText e) { return e.getText() == null ? "" : e.getText().toString().trim(); }
}
