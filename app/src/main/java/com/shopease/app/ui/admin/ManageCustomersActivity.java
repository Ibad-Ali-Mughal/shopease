package com.shopease.app.ui.admin;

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
import com.shopease.app.adapter.CustomerAdapter;
import com.shopease.app.adapter.OrderAdapter;
import com.shopease.app.model.Order;
import com.shopease.app.model.User;
import com.shopease.app.util.Callback;

import java.util.List;
import java.util.Locale;

public class ManageCustomersActivity extends AppCompatActivity {
    private CustomerAdapter adapter;
    private ProgressBar progress;
    private TextView txtEmpty;

    @Override protected void onCreate(Bundle s) {
        super.onCreate(s);
        setContentView(R.layout.activity_manage_customers);
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        progress = findViewById(R.id.progress);
        txtEmpty = findViewById(R.id.txtEmpty);
        RecyclerView rv = findViewById(R.id.rvCustomers);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new CustomerAdapter(this::showCustomer);
        rv.setAdapter(adapter);
        load();
    }

    private void load() {
        progress.setVisibility(View.VISIBLE);
        ShopEaseApp.get().users().getCustomers(new Callback<List<User>>() {
            @Override public void onSuccess(List<User> result) {
                progress.setVisibility(View.GONE);
                adapter.submit(result);
                txtEmpty.setVisibility(result.isEmpty() ? View.VISIBLE : View.GONE);
            }
            @Override public void onError(String message) {
                progress.setVisibility(View.GONE);
                Toast.makeText(ManageCustomersActivity.this, message, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void showCustomer(User u) {
        Dialog d = new Dialog(this);
        d.requestWindowFeature(Window.FEATURE_NO_TITLE);
        d.setContentView(R.layout.dialog_customer_detail);
        ((TextView) d.findViewById(R.id.txtName)).setText(u.getFullName());
        ((TextView) d.findViewById(R.id.txtEmail)).setText(u.getEmail());
        ((TextView) d.findViewById(R.id.txtPhone)).setText(u.getPhone());
        TextView txtOrders = d.findViewById(R.id.txtOrders);
        RecyclerView rv = d.findViewById(R.id.rvOrders);
        rv.setLayoutManager(new LinearLayoutManager(this));
        OrderAdapter oa = new OrderAdapter(false, null);
        rv.setAdapter(oa);
        ShopEaseApp.get().orders().getOrdersForUser(u.getId(), new Callback<List<Order>>() {
            @Override public void onSuccess(List<Order> result) {
                txtOrders.setText(String.format(Locale.US, "Order history (%d)", result.size()));
                oa.submit(result);
            }
            @Override public void onError(String message) { txtOrders.setText("Order history"); }
        });
        d.findViewById(R.id.btnClose).setOnClickListener(v -> d.dismiss());
        d.show();
    }
}
