package com.shopease.app.ui.admin;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.shopease.app.R;
import com.shopease.app.ShopEaseApp;
import com.shopease.app.adapter.AdminProductAdapter;
import com.shopease.app.model.Product;
import com.shopease.app.util.Callback;
import com.shopease.app.util.Constants;

import java.util.List;

public class ManageProductsActivity extends AppCompatActivity implements AdminProductAdapter.OnAction {
    private AdminProductAdapter adapter;
    private ProgressBar progress;
    private TextView txtEmpty;

    @Override protected void onCreate(Bundle s) {
        super.onCreate(s);
        setContentView(R.layout.activity_manage_products);
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        progress = findViewById(R.id.progress);
        txtEmpty = findViewById(R.id.txtEmpty);
        RecyclerView rv = findViewById(R.id.rvProducts);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new AdminProductAdapter(this);
        rv.setAdapter(adapter);
        FloatingActionButton fab = findViewById(R.id.fabAdd);
        fab.setOnClickListener(v -> startActivity(new Intent(this, AddProductActivity.class)));
    }

    @Override protected void onResume() { super.onResume(); load(); }

    private void load() {
        progress.setVisibility(View.VISIBLE);
        ShopEaseApp.get().products().getProducts(new Callback<List<Product>>() {
            @Override public void onSuccess(List<Product> result) {
                progress.setVisibility(View.GONE);
                adapter.submit(result);
                txtEmpty.setVisibility(result.isEmpty() ? View.VISIBLE : View.GONE);
            }
            @Override public void onError(String message) {
                progress.setVisibility(View.GONE);
                Toast.makeText(ManageProductsActivity.this, message, Toast.LENGTH_LONG).show();
            }
        });
    }

    @Override public void onEdit(Product p) {
        Intent i = new Intent(this, EditProductActivity.class);
        i.putExtra(Constants.EXTRA_PRODUCT_ID, p.getId());
        startActivity(i);
    }

    @Override public void onDelete(Product p) {
        new AlertDialog.Builder(this)
                .setTitle("Delete product")
                .setMessage("Delete \"" + p.getName() + "\"?")
                .setPositiveButton("Delete", (d, w) -> ShopEaseApp.get().products().deleteProduct(p.getId(), new Callback<Boolean>() {
                    @Override public void onSuccess(Boolean r) { load(); }
                    @Override public void onError(String message) { Toast.makeText(ManageProductsActivity.this, message, Toast.LENGTH_LONG).show(); }
                }))
                .setNegativeButton("Cancel", null)
                .show();
    }
}
