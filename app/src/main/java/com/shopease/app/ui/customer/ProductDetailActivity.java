package com.shopease.app.ui.customer;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButton;
import com.shopease.app.R;
import com.shopease.app.ShopEaseApp;
import com.shopease.app.model.Product;
import com.shopease.app.util.Callback;
import com.shopease.app.util.Constants;

import java.util.Locale;

public class ProductDetailActivity extends AppCompatActivity {
    private ImageView img;
    private TextView name, price, stock, desc, category;
    private MaterialButton btnAdd;
    private ProgressBar progress;
    private Product product;

    @Override protected void onCreate(Bundle s) {
        super.onCreate(s);
        setContentView(R.layout.activity_product_detail);
        img = findViewById(R.id.imgProduct);
        name = findViewById(R.id.txtName);
        price = findViewById(R.id.txtPrice);
        stock = findViewById(R.id.txtStock);
        desc = findViewById(R.id.txtDescription);
        category = findViewById(R.id.txtCategory);
        btnAdd = findViewById(R.id.btnAddToCart);
        progress = findViewById(R.id.progress);
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        findViewById(R.id.btnCart).setOnClickListener(v -> startActivity(new Intent(this, CartActivity.class)));

        long id = getIntent().getLongExtra(Constants.EXTRA_PRODUCT_ID, 0);
        btnAdd.setOnClickListener(v -> addToCart());
        loadProduct(id);
    }

    private void loadProduct(long id) {
        progress.setVisibility(View.VISIBLE);
        ShopEaseApp.get().products().getProduct(id, new Callback<Product>() {
            @Override public void onSuccess(Product p) {
                progress.setVisibility(View.GONE);
                product = p;
                bind(p);
            }
            @Override public void onError(String message) {
                progress.setVisibility(View.GONE);
                Toast.makeText(ProductDetailActivity.this, message, Toast.LENGTH_LONG).show();
                finish();
            }
        });
    }

    private void bind(Product p) {
        name.setText(p.getName());
        price.setText(String.format(Locale.US, "$%.2f", p.getPrice()));
        stock.setText(String.format(Locale.US, "In stock: %d", p.getStock()));
        desc.setText(p.getDescription());
        category.setText(p.getCategoryName() != null ? p.getCategoryName() : "");
        Glide.with(this).load(p.getImageUrl()).placeholder(R.drawable.ic_placeholder).centerCrop().into(img);
        boolean inStock = p.getStock() > 0;
        btnAdd.setEnabled(inStock);
        btnAdd.setText(inStock ? R.string.action_add_to_cart : R.string.app_name);
        if (!inStock) btnAdd.setText("Out of stock");
    }

    private void addToCart() {
        if (product == null) return;
        btnAdd.setEnabled(false);
        ShopEaseApp.get().cart().addToCart(product.getId(), 1, new Callback<Boolean>() {
            @Override public void onSuccess(Boolean result) {
                btnAdd.setEnabled(true);
                Toast.makeText(ProductDetailActivity.this, "Added to cart", Toast.LENGTH_SHORT).show();
            }
            @Override public void onError(String message) {
                btnAdd.setEnabled(true);
                Toast.makeText(ProductDetailActivity.this, message, Toast.LENGTH_LONG).show();
            }
        });
    }
}
