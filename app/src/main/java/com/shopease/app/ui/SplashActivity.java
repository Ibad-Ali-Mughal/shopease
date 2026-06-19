package com.shopease.app.ui;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

import com.shopease.app.R;
import com.shopease.app.ShopEaseApp;
import com.shopease.app.ui.admin.AdminDashboardActivity;
import com.shopease.app.ui.auth.LoginActivity;
import com.shopease.app.ui.customer.HomeActivity;
import com.shopease.app.util.SessionManager;

/** Branded splash that routes by session + role. */
public class SplashActivity extends AppCompatActivity {
    @Override protected void onCreate(Bundle s) {
        super.onCreate(s);
        setContentView(R.layout.activity_splash);
        new Handler(Looper.getMainLooper()).postDelayed(this::route, 1300);
    }

    private void route() {
        SessionManager session = ShopEaseApp.get().session();
        Intent i;
        if (!session.isLoggedIn()) {
            i = new Intent(this, LoginActivity.class);
        } else if (session.isAdmin()) {
            i = new Intent(this, AdminDashboardActivity.class);
        } else {
            i = new Intent(this, HomeActivity.class);
        }
        startActivity(i);
        finish();
    }
}
