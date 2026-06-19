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
import com.shopease.app.util.Validator;

import java.util.ArrayList;
import java.util.List;

public class AddProductActivity extends AppCompatActivity {
    private TextInputEditText etName, etDescription, etPrice, etStock, etImageUrl;
    private Spinner spCategory;
    private ProgressBar progress;
    private final List<Category> categories = new ArrayList<>();

    @Override protected void onCreate(Bundle s) {
        super.onCreate(s);
        setContentView(R.layout.activity_add_product);
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        etName = findViewById(R.id.etName);
        etDescription = findViewById(R.id.etDescription);
        etPrice = findViewById(R.id.etPrice);
        etStock = findViewById(R.id.etStock);
        etImageUrl = findViewById(R.id.etImageUrl);
        spCategory = findViewById(R.id.spCategory);
        progress = findViewById(R.id.progress);
        ((MaterialButton) findViewById(R.id.btnSave)).setOnClickListener(v -> save());
        loadCategories();
    }

    private void loadCategories() {
        ShopEaseApp.get().categories().getCategories(new Callback<List<Category>>() {
            @Override public void onSuccess(List<Category> result) {
                categories.clear(); categories.addAll(result);
                ArrayAdapter<Category> a = new ArrayAdapter<>(AddProductActivity.this,
                        android.R.layout.simple_spinner_dropdown_item, categories);
                spCategory.setAdapter(a);
            }
            @Override public void onError(String message) { Toast.makeText(AddProductActivity.this, message, Toast.LENGTH_LONG).show(); }
        });
    }

    private void save() {
        String name = text(etName), desc = text(etDescription), priceS = text(etPrice), stockS = text(etStock), img = text(etImageUrl);
        if (!Validator.isNotEmpty(name)) { etName.setError("Required"); return; }
        if (!Validator.isNotEmpty(priceS)) { etPrice.setError("Required"); return; }
        if (!Validator.isNotEmpty(stockS)) { etStock.setError("Required"); return; }
        if (categories.isEmpty()) { Toast.makeText(this, "Create a category first", Toast.LENGTH_LONG).show(); return; }

        Product p = new Product();
        p.setName(name);
        p.setDescription(desc);
        p.setPrice(Double.parseDouble(priceS));
        p.setStock(Integer.parseInt(stockS));
        p.setImageUrl(img);
        p.setCategoryId(((Category) spCategory.getSelectedItem()).getId());

        progress.setVisibility(View.VISIBLE);
        ShopEaseApp.get().products().addProduct(p, new Callback<Product>() {
            @Override public void onSuccess(Product result) {
                progress.setVisibility(View.GONE);
                Toast.makeText(AddProductActivity.this, "Product added", Toast.LENGTH_SHORT).show();
                finish();
            }
            @Override public void onError(String message) {
                progress.setVisibility(View.GONE);
                Toast.makeText(AddProductActivity.this, message, Toast.LENGTH_LONG).show();
            }
        });
    }

    private String text(TextInputEditText e) { return e.getText() == null ? "" : e.getText().toString().trim(); }
}
