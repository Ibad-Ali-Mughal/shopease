package com.shopease.app.ui.customer;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.shopease.app.R;
import com.shopease.app.ShopEaseApp;
import com.shopease.app.ui.auth.LoginActivity;
import com.shopease.app.util.Callback;
import com.shopease.app.util.SessionManager;
import com.shopease.app.util.Validator;

public class ProfileActivity extends AppCompatActivity {
    private TextInputEditText etName, etPhone, etEmail;
    private ProgressBar progress;

    @Override protected void onCreate(Bundle s) {
        super.onCreate(s);
        setContentView(R.layout.activity_profile);
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        etName = findViewById(R.id.etName);
        etPhone = findViewById(R.id.etPhone);
        etEmail = findViewById(R.id.etEmail);
        progress = findViewById(R.id.progress);

        SessionManager session = ShopEaseApp.get().session();
        etName.setText(session.getFullName());
        etPhone.setText(session.getPhone());
        etEmail.setText(session.getEmail());
        etEmail.setEnabled(false);

        ((MaterialButton) findViewById(R.id.btnSave)).setOnClickListener(v -> save());
        ((MaterialButton) findViewById(R.id.btnChangePassword)).setOnClickListener(v -> changePassword());
        ((MaterialButton) findViewById(R.id.btnLogout)).setOnClickListener(v -> logout());
    }

    private void save() {
        String name = text(etName), phone = text(etPhone);
        if (!Validator.isNotEmpty(name)) { etName.setError("Required"); return; }
        if (!Validator.isPhone(phone)) { etPhone.setError("Enter a valid phone"); return; }
        progress.setVisibility(View.VISIBLE);
        ShopEaseApp.get().users().updateProfile(name, phone, new Callback<Boolean>() {
            @Override public void onSuccess(Boolean r) {
                progress.setVisibility(View.GONE);
                Toast.makeText(ProfileActivity.this, "Profile updated", Toast.LENGTH_SHORT).show();
            }
            @Override public void onError(String message) {
                progress.setVisibility(View.GONE);
                Toast.makeText(ProfileActivity.this, message, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void changePassword() {
        final EditText input = new EditText(this);
        input.setHint("New password (min 6 chars)");
        new AlertDialog.Builder(this)
                .setTitle("Change Password")
                .setView(input)
                .setPositiveButton("Update", (dialog, which) -> {
                    String pass = input.getText().toString();
                    if (!Validator.isValidPassword(pass)) {
                        Toast.makeText(this, "Password too short", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    ShopEaseApp.get().auth().changePassword(pass, new Callback<Boolean>() {
                        @Override public void onSuccess(Boolean r) { Toast.makeText(ProfileActivity.this, "Password changed", Toast.LENGTH_SHORT).show(); }
                        @Override public void onError(String message) { Toast.makeText(ProfileActivity.this, message, Toast.LENGTH_LONG).show(); }
                    });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void logout() {
        ShopEaseApp.get().auth().logout();
        Intent i = new Intent(this, LoginActivity.class);
        startActivity(i);
        finishAffinity();
    }

    private String text(TextInputEditText e) { return e.getText() == null ? "" : e.getText().toString().trim(); }
}
