package com.shopease.app.ui.auth;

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
import com.shopease.app.ui.admin.AdminLoginActivity;
import com.shopease.app.ui.customer.HomeActivity;
import com.shopease.app.util.Callback;
import com.shopease.app.util.Validator;

public class LoginActivity extends AppCompatActivity {
    private TextInputEditText etEmail, etPassword;
    private MaterialButton btnLogin;
    private View progress;

    @Override protected void onCreate(Bundle s) {
        super.onCreate(s);
        setContentView(R.layout.activity_login);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        progress = findViewById(R.id.progress);

        btnLogin.setOnClickListener(v -> attemptLogin());
        findViewById(R.id.txtRegister).setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class)));
        findViewById(R.id.txtForgot).setOnClickListener(v ->
                startActivity(new Intent(this, ForgotPasswordActivity.class)));
        findViewById(R.id.txtAdminLogin).setOnClickListener(v ->
                startActivity(new Intent(this, AdminLoginActivity.class)));
    }

    private void attemptLogin() {
        String email = text(etEmail), pass = text(etPassword);
        if (!Validator.isEmail(email)) { etEmail.setError("Enter a valid email"); return; }
        if (!Validator.isValidPassword(pass)) { etPassword.setError("Min 6 characters"); return; }
        setLoading(true);
        ShopEaseApp.get().auth().login(email, pass, new Callback<User>() {
            @Override public void onSuccess(User u) {
                setLoading(false);
                startActivity(new Intent(LoginActivity.this, HomeActivity.class));
                finishAffinity();
            }
            @Override public void onError(String message) {
                setLoading(false);
                Toast.makeText(LoginActivity.this, message, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void setLoading(boolean l) {
        progress.setVisibility(l ? View.VISIBLE : View.GONE);
        btnLogin.setEnabled(!l);
    }
    private String text(TextInputEditText e) { return e.getText() == null ? "" : e.getText().toString().trim(); }
}
