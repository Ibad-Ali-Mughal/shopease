package com.shopease.app.ui.customer;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.shopease.app.R;
import com.shopease.app.ShopEaseApp;
import com.shopease.app.adapter.CartAdapter;
import com.shopease.app.model.CartItem;
import com.shopease.app.util.Callback;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class CartActivity extends AppCompatActivity implements CartAdapter.OnCartAction {
    private CartAdapter adapter;
    private TextView txtTotal, txtEmpty;
    private ProgressBar progress;
    private MaterialButton btnCheckout;
    private final List<CartItem> items = new ArrayList<>();

    @Override protected void onCreate(Bundle s) {
        super.onCreate(s);
        setContentView(R.layout.activity_cart);
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        txtTotal = findViewById(R.id.txtTotal);
        txtEmpty = findViewById(R.id.txtEmpty);
        progress = findViewById(R.id.progress);
        btnCheckout = findViewById(R.id.btnCheckout);

        RecyclerView rv = findViewById(R.id.rvCart);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new CartAdapter(this);
        rv.setAdapter(adapter);

        btnCheckout.setOnClickListener(v -> {
            if (items.isEmpty()) { Toast.makeText(this, "Your cart is empty", Toast.LENGTH_SHORT).show(); return; }
            startActivity(new Intent(this, CheckoutActivity.class));
        });
    }

    @Override protected void onResume() { super.onResume(); loadCart(); }

    private void loadCart() {
        progress.setVisibility(View.VISIBLE);
        ShopEaseApp.get().cart().getCart(new Callback<List<CartItem>>() {
            @Override public void onSuccess(List<CartItem> result) {
                progress.setVisibility(View.GONE);
                items.clear(); items.addAll(result);
                adapter.submit(items);
                render();
            }
            @Override public void onError(String message) {
                progress.setVisibility(View.GONE);
                Toast.makeText(CartActivity.this, message, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void render() {
        double total = 0; for (CartItem c : items) total += c.getLineTotal();
        txtTotal.setText(String.format(Locale.US, "$%.2f", total));
        txtEmpty.setVisibility(items.isEmpty() ? View.VISIBLE : View.GONE);
        btnCheckout.setEnabled(!items.isEmpty());
    }

    @Override public void onIncrease(CartItem item) { changeQty(item, item.getQuantity() + 1); }
    @Override public void onDecrease(CartItem item) { changeQty(item, item.getQuantity() - 1); }

    private void changeQty(CartItem item, int qty) {
        ShopEaseApp.get().cart().updateQuantity(item.getId(), qty, new Callback<Boolean>() {
            @Override public void onSuccess(Boolean r) { loadCart(); }
            @Override public void onError(String message) { Toast.makeText(CartActivity.this, message, Toast.LENGTH_LONG).show(); }
        });
    }

    @Override public void onRemove(CartItem item) {
        ShopEaseApp.get().cart().removeItem(item.getId(), new Callback<Boolean>() {
            @Override public void onSuccess(Boolean r) { loadCart(); }
            @Override public void onError(String message) { Toast.makeText(CartActivity.this, message, Toast.LENGTH_LONG).show(); }
        });
    }
}
