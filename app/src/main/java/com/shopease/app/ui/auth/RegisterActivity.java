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
import com.shopease.app.ui.customer.HomeActivity;
import com.shopease.app.util.Callback;
import com.shopease.app.util.Validator;

public class RegisterActivity extends AppCompatActivity {
    private TextInputEditText etName, etPhone, etEmail, etPassword;
    private MaterialButton btnRegister;
    private View progress;

    @Override protected void onCreate(Bundle s) {
        super.onCreate(s);
        setContentView(R.layout.activity_register);
        etName = findViewById(R.id.etName);
        etPhone = findViewById(R.id.etPhone);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnRegister = findViewById(R.id.btnRegister);
        progress = findViewById(R.id.progress);

        btnRegister.setOnClickListener(v -> attemptRegister());
        findViewById(R.id.txtLogin).setOnClickListener(v -> finish());
    }

    private void attemptRegister() {
        String name = text(etName), phone = text(etPhone), email = text(etEmail), pass = text(etPassword);
        if (!Validator.isNotEmpty(name)) { etName.setError("Required"); return; }
        if (!Validator.isPhone(phone)) { etPhone.setError("Enter a valid phone"); return; }
        if (!Validator.isEmail(email)) { etEmail.setError("Enter a valid email"); return; }
        if (!Validator.isValidPassword(pass)) { etPassword.setError("Min 6 characters"); return; }
        setLoading(true);
        ShopEaseApp.get().auth().register(name, phone, email, pass, new Callback<User>() {
            @Override public void onSuccess(User u) {
                setLoading(false);
                if (ShopEaseApp.get().session().isLoggedIn()) {
                    startActivity(new Intent(RegisterActivity.this, HomeActivity.class));
                    finishAffinity();
                } else {
                    Toast.makeText(RegisterActivity.this,
                            "Account created. Please check your email to confirm, then log in.",
                            Toast.LENGTH_LONG).show();
                    finish();
                }
            }
            @Override public void onError(String message) {
                setLoading(false);
                Toast.makeText(RegisterActivity.this, message, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void setLoading(boolean l) {
        progress.setVisibility(l ? View.VISIBLE : View.GONE);
        btnRegister.setEnabled(!l);
    }
    private String text(TextInputEditText e) { return e.getText() == null ? "" : e.getText().toString().trim(); }
}
