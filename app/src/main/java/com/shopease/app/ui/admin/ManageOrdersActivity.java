package com.shopease.app.ui.admin;

import android.app.Dialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.Window;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Spinner;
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
import com.shopease.app.util.Constants;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ManageOrdersActivity extends AppCompatActivity {
    private OrderAdapter adapter;
    private ProgressBar progress;
    private TextView txtEmpty;
    private final List<Order> all = new ArrayList<>();
    private String query = "";

    @Override protected void onCreate(Bundle s) {
        super.onCreate(s);
        setContentView(R.layout.activity_manage_orders);
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        progress = findViewById(R.id.progress);
        txtEmpty = findViewById(R.id.txtEmpty);
        RecyclerView rv = findViewById(R.id.rvOrders);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new OrderAdapter(true, this::showOrderDialog);
        rv.setAdapter(adapter);

        EditText etSearch = findViewById(R.id.etSearch);
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence c, int i, int j, int k) {}
            @Override public void onTextChanged(CharSequence c, int i, int j, int k) { query = c.toString().trim().toLowerCase(Locale.US); applyFilter(); }
            @Override public void afterTextChanged(Editable e) {}
        });
    }

    @Override protected void onResume() { super.onResume(); load(); }

    private void load() {
        progress.setVisibility(View.VISIBLE);
        ShopEaseApp.get().orders().getAllOrders(new Callback<List<Order>>() {
            @Override public void onSuccess(List<Order> result) {
                progress.setVisibility(View.GONE);
                all.clear(); all.addAll(result);
                applyFilter();
            }
            @Override public void onError(String message) {
                progress.setVisibility(View.GONE);
                Toast.makeText(ManageOrdersActivity.this, message, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void applyFilter() {
        List<Order> filtered = new ArrayList<>();
        for (Order o : all) {
            String hay = ("#" + o.getId() + " " + (o.getCustomerName() == null ? "" : o.getCustomerName()) + " " + o.getOrderStatus()).toLowerCase(Locale.US);
            if (query.isEmpty() || hay.contains(query)) filtered.add(o);
        }
        adapter.submit(filtered);
        txtEmpty.setVisibility(filtered.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void showOrderDialog(Order o) {
        Dialog d = new Dialog(this);
        d.requestWindowFeature(Window.FEATURE_NO_TITLE);
        d.setContentView(R.layout.dialog_manage_order);
        ((TextView) d.findViewById(R.id.txtTitle)).setText(String.format(Locale.US, "Order #%d", o.getId()));
        ((TextView) d.findViewById(R.id.txtCustomer)).setText("Customer: " + (o.getCustomerName() == null ? "-" : o.getCustomerName()) + "  " + (o.getCustomerPhone() == null ? "" : o.getCustomerPhone()));
        ((TextView) d.findViewById(R.id.txtAddress)).setText("Address: " + o.getAddress() + ", " + o.getCity());
        ((TextView) d.findViewById(R.id.txtTotal)).setText(String.format(Locale.US, "Total: $%.2f (COD)", o.getTotalAmount()));

        RecyclerView rv = d.findViewById(R.id.rvItems);
        rv.setLayoutManager(new LinearLayoutManager(this));
        OrderItemAdapter ia = new OrderItemAdapter();
        rv.setAdapter(ia);
        ia.submit(o.getItems());

        Spinner sp = d.findViewById(R.id.spStatus);
        ArrayAdapter<String> sa = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, Constants.ORDER_STATUSES);
        sp.setAdapter(sa);
        for (int i = 0; i < Constants.ORDER_STATUSES.length; i++) {
            if (Constants.ORDER_STATUSES[i].equals(o.getOrderStatus())) { sp.setSelection(i); break; }
        }
        d.findViewById(R.id.btnUpdate).setOnClickListener(v -> {
            String status = (String) sp.getSelectedItem();
            ShopEaseApp.get().orders().updateOrderStatus(o.getId(), status, new Callback<Boolean>() {
                @Override public void onSuccess(Boolean r) {
                    Toast.makeText(ManageOrdersActivity.this, "Status updated", Toast.LENGTH_SHORT).show();
                    d.dismiss(); load();
                }
                @Override public void onError(String message) { Toast.makeText(ManageOrdersActivity.this, message, Toast.LENGTH_LONG).show(); }
            });
        });
        d.findViewById(R.id.btnClose).setOnClickListener(v -> d.dismiss());
        d.show();
        if (d.getWindow() != null) {
            d.getWindow().setLayout(
                    (int) (getResources().getDisplayMetrics().widthPixels * 0.95),
                    android.view.ViewGroup.LayoutParams.WRAP_CONTENT
            );
        }
    }
}
