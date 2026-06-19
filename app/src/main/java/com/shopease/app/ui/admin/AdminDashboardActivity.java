package com.shopease.app.ui.admin;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.shopease.app.R;
import com.shopease.app.ShopEaseApp;
import com.shopease.app.model.DashboardStats;
import com.shopease.app.ui.auth.LoginActivity;
import com.shopease.app.util.Callback;

import java.util.Locale;

public class AdminDashboardActivity extends AppCompatActivity {
    private TextView tProducts, tCustomers, tOrders, tPending, tDelivered, tRevenue;
    private ProgressBar progress;

    @Override protected void onCreate(Bundle s) {
        super.onCreate(s);
        setContentView(R.layout.activity_admin_dashboard);
        tProducts = findViewById(R.id.statProducts);
        tCustomers = findViewById(R.id.statCustomers);
        tOrders = findViewById(R.id.statOrders);
        tPending = findViewById(R.id.statPending);
        tDelivered = findViewById(R.id.statDelivered);
        tRevenue = findViewById(R.id.statRevenue);
        progress = findViewById(R.id.progress);

        findViewById(R.id.cardManageProducts).setOnClickListener(v -> startActivity(new Intent(this, ManageProductsActivity.class)));
        findViewById(R.id.cardManageOrders).setOnClickListener(v -> startActivity(new Intent(this, ManageOrdersActivity.class)));
        findViewById(R.id.cardManageCustomers).setOnClickListener(v -> startActivity(new Intent(this, ManageCustomersActivity.class)));
        findViewById(R.id.cardPayments).setOnClickListener(v -> startActivity(new Intent(this, PaymentDetailsActivity.class)));
        findViewById(R.id.btnLogout).setOnClickListener(v -> logout());
    }

    @Override protected void onResume() { super.onResume(); load(); }

    private void load() {
        progress.setVisibility(View.VISIBLE);
        ShopEaseApp.get().orders().getDashboardStats(new Callback<DashboardStats>() {
            @Override public void onSuccess(DashboardStats s) {
                progress.setVisibility(View.GONE);
                tProducts.setText(String.valueOf(s.totalProducts));
                tCustomers.setText(String.valueOf(s.totalCustomers));
                tOrders.setText(String.valueOf(s.totalOrders));
                tPending.setText(String.valueOf(s.pendingOrders));
                tDelivered.setText(String.valueOf(s.deliveredOrders));
                tRevenue.setText(String.format(Locale.US, "$%.2f", s.totalRevenue));
            }
            @Override public void onError(String message) {
                progress.setVisibility(View.GONE);
                Toast.makeText(AdminDashboardActivity.this, message, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void logout() {
        ShopEaseApp.get().auth().logout();
        startActivity(new Intent(this, LoginActivity.class));
        finishAffinity();
    }
}
