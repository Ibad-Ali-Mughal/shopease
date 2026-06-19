package com.shopease.app.ui.customer;

import android.app.Dialog;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.shopease.app.R;
import com.shopease.app.ShopEaseApp;
import com.shopease.app.adapter.OrderAdapter;
import com.shopease.app.adapter.OrderItemAdapter;
import com.shopease.app.model.Order;
import com.shopease.app.util.Callback;

import java.util.List;
import java.util.Locale;

public class OrderHistoryActivity extends AppCompatActivity {
    private OrderAdapter adapter;
    private ProgressBar progress;
    private TextView txtEmpty;

    @Override protected void onCreate(Bundle s) {
        super.onCreate(s);
        setContentView(R.layout.activity_order_history);
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        progress = findViewById(R.id.progress);
        txtEmpty = findViewById(R.id.txtEmpty);
        RecyclerView rv = findViewById(R.id.rvOrders);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new OrderAdapter(false, this::showDetail);
        rv.setAdapter(adapter);
        load();
    }

    private void load() {
        progress.setVisibility(View.VISIBLE);
        ShopEaseApp.get().orders().getMyOrders(new Callback<List<Order>>() {
            @Override public void onSuccess(List<Order> result) {
                progress.setVisibility(View.GONE);
                adapter.submit(result);
                txtEmpty.setVisibility(result.isEmpty() ? View.VISIBLE : View.GONE);
            }
            @Override public void onError(String message) {
                progress.setVisibility(View.GONE);
                Toast.makeText(OrderHistoryActivity.this, message, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void showDetail(Order o) {
        Dialog d = new Dialog(this);
        d.requestWindowFeature(Window.FEATURE_NO_TITLE);
        d.setContentView(R.layout.dialog_order_detail);
        ((TextView) d.findViewById(R.id.txtTitle)).setText(String.format(Locale.US, "Order #%d", o.getId()));
        ((TextView) d.findViewById(R.id.txtStatus)).setText("Status: " + o.getOrderStatus());
        ((TextView) d.findViewById(R.id.txtAddress)).setText("Ship to: " + o.getAddress() + ", " + o.getCity());
        ((TextView) d.findViewById(R.id.txtTotal)).setText(String.format(Locale.US, "Total: $%.2f (COD)", o.getTotalAmount()));
        RecyclerView rv = d.findViewById(R.id.rvItems);
        rv.setLayoutManager(new LinearLayoutManager(this));
        OrderItemAdapter ia = new OrderItemAdapter();
        rv.setAdapter(ia);
        ia.submit(o.getItems());
        d.findViewById(R.id.btnClose).setOnClickListener(v -> d.dismiss());
        d.show();
    }
}
