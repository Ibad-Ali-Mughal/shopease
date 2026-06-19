package com.shopease.app.ui.admin;

import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.shopease.app.R;
import com.shopease.app.ShopEaseApp;
import com.shopease.app.adapter.PaymentAdapter;
import com.shopease.app.model.Order;
import com.shopease.app.util.Callback;
import com.shopease.app.util.Constants;

import java.util.List;

public class PaymentDetailsActivity extends AppCompatActivity implements PaymentAdapter.OnToggle {
    private PaymentAdapter adapter;
    private ProgressBar progress;
    private TextView txtEmpty;

    @Override protected void onCreate(Bundle s) {
        super.onCreate(s);
        setContentView(R.layout.activity_payment_details);
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        progress = findViewById(R.id.progress);
        txtEmpty = findViewById(R.id.txtEmpty);
        RecyclerView rv = findViewById(R.id.rvPayments);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new PaymentAdapter(this);
        rv.setAdapter(adapter);
        load();
    }

    private void load() {
        progress.setVisibility(View.VISIBLE);
        ShopEaseApp.get().orders().getAllOrders(new Callback<List<Order>>() {
            @Override public void onSuccess(List<Order> result) {
                progress.setVisibility(View.GONE);
                adapter.submit(result);
                txtEmpty.setVisibility(result.isEmpty() ? View.VISIBLE : View.GONE);
            }
            @Override public void onError(String message) {
                progress.setVisibility(View.GONE);
                Toast.makeText(PaymentDetailsActivity.this, message, Toast.LENGTH_LONG).show();
            }
        });
    }

    @Override public void onToggle(Order o) {
        String next = Constants.PAY_COLLECTED.equals(o.getPaymentStatus()) ? Constants.PAY_PENDING : Constants.PAY_COLLECTED;
        ShopEaseApp.get().orders().updatePaymentStatus(o.getId(), next, new Callback<Boolean>() {
            @Override public void onSuccess(Boolean r) { load(); }
            @Override public void onError(String message) { Toast.makeText(PaymentDetailsActivity.this, message, Toast.LENGTH_LONG).show(); }
        });
    }
}
