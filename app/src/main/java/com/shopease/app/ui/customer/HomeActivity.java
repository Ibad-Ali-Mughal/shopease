package com.shopease.app.ui.customer;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.shopease.app.R;
import com.shopease.app.ShopEaseApp;
import com.shopease.app.adapter.CategoryAdapter;
import com.shopease.app.adapter.ProductAdapter;
import com.shopease.app.model.Category;
import com.shopease.app.model.Product;
import com.shopease.app.ui.auth.LoginActivity;
import com.shopease.app.util.Callback;
import com.shopease.app.util.Constants;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Customer home: product grid + search + category filter. */
public class HomeActivity extends AppCompatActivity {
    private ProductAdapter productAdapter;
    private CategoryAdapter categoryAdapter;
    private ProgressBar progress;
    private TextView txtEmpty;
    private SwipeRefreshLayout refresh;
    private final List<Product> all = new ArrayList<>();
    private long activeCategory = 0;
    private String query = "";

    @Override protected void onCreate(Bundle s) {
        super.onCreate(s);
        setContentView(R.layout.activity_home);
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        progress = findViewById(R.id.progress);
        txtEmpty = findViewById(R.id.txtEmpty);
        refresh = findViewById(R.id.refresh);

        RecyclerView rvProducts = findViewById(R.id.rvProducts);
        rvProducts.setLayoutManager(new GridLayoutManager(this, 2));
        productAdapter = new ProductAdapter(this::openDetail);
        rvProducts.setAdapter(productAdapter);

        RecyclerView rvCats = findViewById(R.id.rvCategories);
        rvCats.setLayoutManager(new LinearLayoutManager(this, RecyclerView.HORIZONTAL, false));
        categoryAdapter = new CategoryAdapter((c, pos) -> { activeCategory = c.getId(); applyFilters(); });
        rvCats.setAdapter(categoryAdapter);

        EditText etSearch = findViewById(R.id.etSearch);
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence c, int i, int j, int k) {}
            @Override public void onTextChanged(CharSequence c, int i, int j, int k) { query = c.toString().trim().toLowerCase(Locale.US); applyFilters(); }
            @Override public void afterTextChanged(Editable e) {}
        });

        refresh.setOnRefreshListener(this::loadData);
        loadCategories();
        loadData();
    }

    private void loadCategories() {
        ShopEaseApp.get().categories().getCategories(new Callback<List<Category>>() {
            @Override public void onSuccess(List<Category> result) { categoryAdapter.submit(result); }
            @Override public void onError(String message) { /* non-fatal */ }
        });
    }

    private void loadData() {
        progress.setVisibility(View.VISIBLE);
        ShopEaseApp.get().products().getProducts(new Callback<List<Product>>() {
            @Override public void onSuccess(List<Product> result) {
                progress.setVisibility(View.GONE);
                refresh.setRefreshing(false);
                all.clear(); all.addAll(result);
                applyFilters();
            }
            @Override public void onError(String message) {
                progress.setVisibility(View.GONE);
                refresh.setRefreshing(false);
                Toast.makeText(HomeActivity.this, message, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void applyFilters() {
        List<Product> filtered = new ArrayList<>();
        for (Product p : all) {
            boolean catOk = activeCategory == 0 || p.getCategoryId() == activeCategory;
            boolean qOk = query.isEmpty() || p.getName().toLowerCase(Locale.US).contains(query);
            if (catOk && qOk) filtered.add(p);
        }
        productAdapter.submit(filtered);
        txtEmpty.setVisibility(filtered.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void openDetail(Product p) {
        Intent i = new Intent(this, ProductDetailActivity.class);
        i.putExtra(Constants.EXTRA_PRODUCT_ID, p.getId());
        startActivity(i);
    }

    @Override public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_home, menu);
        return true;
    }

    @Override public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_cart) { startActivity(new Intent(this, CartActivity.class)); return true; }
        if (id == R.id.action_orders) { startActivity(new Intent(this, OrderHistoryActivity.class)); return true; }
        if (id == R.id.action_profile) { startActivity(new Intent(this, ProfileActivity.class)); return true; }
        if (id == R.id.action_logout) { logout(); return true; }
        return super.onOptionsItemSelected(item);
    }

    private void logout() {
        ShopEaseApp.get().auth().logout();
        Intent i = new Intent(this, LoginActivity.class);
        startActivity(i);
        finishAffinity();
    }

    @Override protected void onResume() { super.onResume(); }
}
