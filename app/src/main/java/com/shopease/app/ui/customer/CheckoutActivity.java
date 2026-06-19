package com.shopease.app.ui.customer;

import android.app.Dialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.shopease.app.R;
import com.shopease.app.ShopEaseApp;
import com.shopease.app.model.CartItem;
import com.shopease.app.model.Order;
import com.shopease.app.util.Callback;
import com.shopease.app.util.Validator;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class CheckoutActivity extends AppCompatActivity {
    private TextInputEditText etName, etPhone, etAddress, etCity;
    private TextView txtTotal;
    private MaterialButton btnPlace;
    private ProgressBar progress;
    private final List<CartItem> cart = new ArrayList<>();
    private double total = 0;

    @Override protected void onCreate(Bundle s) {
        super.onCreate(s);
        setContentView(R.layout.activity_checkout);
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        etName = findViewById(R.id.etName);
        etPhone = findViewById(R.id.etPhone);
        etAddress = findViewById(R.id.etAddress);
        etCity = findViewById(R.id.etCity);
        txtTotal = findViewById(R.id.txtTotal);
        btnPlace = findViewById(R.id.btnPlaceOrder);
        progress = findViewById(R.id.progress);

        // Prefill from session profile
        etName.setText(ShopEaseApp.get().session().getFullName());
        etPhone.setText(ShopEaseApp.get().session().getPhone());

        btnPlace.setOnClickListener(v -> placeOrder());
        loadCart();
    }

    private void loadCart() {
        progress.setVisibility(View.VISIBLE);
        ShopEaseApp.get().cart().getCart(new Callback<List<CartItem>>() {
            @Override public void onSuccess(List<CartItem> result) {
                progress.setVisibility(View.GONE);
                cart.clear(); cart.addAll(result);
                total = 0; for (CartItem c : cart) total += c.getLineTotal();
                txtTotal.setText(String.format(Locale.US, "Total (COD): $%.2f", total));
            }
            @Override public void onError(String message) {
                progress.setVisibility(View.GONE);
                Toast.makeText(CheckoutActivity.this, message, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void placeOrder() {
        String name = text(etName), phone = text(etPhone), address = text(etAddress), city = text(etCity);
        if (!Validator.isNotEmpty(name)) { etName.setError("Required"); return; }
        if (!Validator.isPhone(phone)) { etPhone.setError("Enter a valid phone"); return; }
        if (!Validator.isNotEmpty(address)) { etAddress.setError("Required"); return; }
        if (!Validator.isNotEmpty(city)) { etCity.setError("Required"); return; }
        if (cart.isEmpty()) { Toast.makeText(this, "Your cart is empty", Toast.LENGTH_SHORT).show(); return; }

        progress.setVisibility(View.VISIBLE); btnPlace.setEnabled(false);
        // Persist any profile edits made on checkout
        ShopEaseApp.get().users().updateProfile(name, phone, new Callback<Boolean>() {
            @Override public void onSuccess(Boolean r) {}
            @Override public void onError(String m) {}
        });
        ShopEaseApp.get().orders().placeOrder(address, city, cart, new Callback<Order>() {
            @Override public void onSuccess(Order order) {
                progress.setVisibility(View.GONE); btnPlace.setEnabled(true);
                showConfirmation(order);
            }
            @Override public void onError(String message) {
                progress.setVisibility(View.GONE); btnPlace.setEnabled(true);
                Toast.makeText(CheckoutActivity.this, message, Toast.LENGTH_LONG).show();
            }
        });
    }

    /** Order confirmation popup dialog. */
    private void showConfirmation(Order order) {
        Dialog d = new Dialog(this);
        d.requestWindowFeature(Window.FEATURE_NO_TITLE);
        d.setContentView(R.layout.dialog_order_confirmation);
        d.setCancelable(false);
        ((TextView) d.findViewById(R.id.txtOrderId)).setText(String.format(Locale.US, "Order ID: #%d", order.getId()));
        String date = order.getCreatedAt() != null && order.getCreatedAt().length() >= 10
                ? order.getCreatedAt().substring(0, 10) : order.getCreatedAt();
        ((TextView) d.findViewById(R.id.txtOrderDate)).setText("Order Date: " + date);
        ((TextView) d.findViewById(R.id.txtPaymentMethod)).setText("Payment Method: Cash on Delivery");

        d.findViewById(R.id.btnContinue).setOnClickListener(v -> {
            d.dismiss();
            Intent i = new Intent(this, HomeActivity.class);
            i.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(i);
            finish();
        });
        d.findViewById(R.id.btnViewOrders).setOnClickListener(v -> {
            d.dismiss();
            startActivity(new Intent(this, OrderHistoryActivity.class));
            finish();
        });
        d.show();
    }

    private String text(TextInputEditText e) { return e.getText() == null ? "" : e.getText().toString().trim(); }
}
