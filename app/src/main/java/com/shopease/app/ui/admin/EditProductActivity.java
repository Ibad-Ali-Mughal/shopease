package com.shopease.app.ui.admin;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.shopease.app.R;
import com.shopease.app.ShopEaseApp;
import com.shopease.app.model.Category;
import com.shopease.app.model.Product;
import com.shopease.app.util.Callback;
import com.shopease.app.util.Constants;
import com.shopease.app.util.Validator;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class EditProductActivity extends AppCompatActivity {
    private TextInputEditText etName, etDescription, etPrice, etStock, etImageUrl;
    private Spinner spCategory;
    private ProgressBar progress;
    private final List<Category> categories = new ArrayList<>();
    private Product product;
    private long productId;

    @Override protected void onCreate(Bundle s) {
        super.onCreate(s);
        setContentView(R.layout.activity_edit_product);
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        etName = findViewById(R.id.etName);
        etDescription = findViewById(R.id.etDescription);
        etPrice = findViewById(R.id.etPrice);
        etStock = findViewById(R.id.etStock);
        etImageUrl = findViewById(R.id.etImageUrl);
        spCategory = findViewById(R.id.spCategory);
        progress = findViewById(R.id.progress);
        ((MaterialButton) findViewById(R.id.btnSave)).setOnClickListener(v -> save());
        productId = getIntent().getLongExtra(Constants.EXTRA_PRODUCT_ID, 0);
        loadCategoriesThenProduct();
    }

    private void loadCategoriesThenProduct() {
        progress.setVisibility(View.VISIBLE);
        ShopEaseApp.get().categories().getCategories(new Callback<List<Category>>() {
            @Override public void onSuccess(List<Category> result) {
                categories.clear(); categories.addAll(result);
                ArrayAdapter<Category> a = new ArrayAdapter<>(EditProductActivity.this,
                        android.R.layout.simple_spinner_dropdown_item, categories);
                spCategory.setAdapter(a);
                loadProduct();
            }
            @Override public void onError(String message) {
                progress.setVisibility(View.GONE);
                Toast.makeText(EditProductActivity.this, message, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void loadProduct() {
        ShopEaseApp.get().products().getProduct(productId, new Callback<Product>() {
            @Override public void onSuccess(Product p) {
                progress.setVisibility(View.GONE);
                product = p;
                etName.setText(p.getName());
                etDescription.setText(p.getDescription());
                etPrice.setText(String.format(Locale.US, "%.2f", p.getPrice()));
                etStock.setText(String.valueOf(p.getStock()));
                etImageUrl.setText(p.getImageUrl());
                for (int i = 0; i < categories.size(); i++) {
                    if (categories.get(i).getId() == p.getCategoryId()) { spCategory.setSelection(i); break; }
                }
            }
            @Override public void onError(String message) {
                progress.setVisibility(View.GONE);
                Toast.makeText(EditProductActivity.this, message, Toast.LENGTH_LONG).show();
                finish();
            }
        });
    }

    private void save() {
        if (product == null) return;
        String name = text(etName), priceS = text(etPrice), stockS = text(etStock);
        if (!Validator.isNotEmpty(name)) { etName.setError("Required"); return; }
        if (!Validator.isNotEmpty(priceS)) { etPrice.setError("Required"); return; }
        if (!Validator.isNotEmpty(stockS)) { etStock.setError("Required"); return; }
        product.setName(name);
        product.setDescription(text(etDescription));
        product.setPrice(Double.parseDouble(priceS));
        product.setStock(Integer.parseInt(stockS));
        product.setImageUrl(text(etImageUrl));
        if (spCategory.getSelectedItem() != null) product.setCategoryId(((Category) spCategory.getSelectedItem()).getId());

        progress.setVisibility(View.VISIBLE);
        ShopEaseApp.get().products().updateProduct(product, new Callback<Product>() {
            @Override public void onSuccess(Product result) {
                progress.setVisibility(View.GONE);
                Toast.makeText(EditProductActivity.this, "Product updated", Toast.LENGTH_SHORT).show();
                finish();
            }
            @Override public void onError(String message) {
                progress.setVisibility(View.GONE);
                Toast.makeText(EditProductActivity.this, message, Toast.LENGTH_LONG).show();
            }
        });
    }

    private String text(TextInputEditText e) { return e.getText() == null ? "" : e.getText().toString().trim(); }
}
