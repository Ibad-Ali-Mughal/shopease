package com.shopease.app.data.repository;

import com.shopease.app.data.network.SupabaseDatabaseService;
import com.shopease.app.model.Product;
import com.shopease.app.util.AppExecutors;
import com.shopease.app.util.Callback;
import com.shopease.app.util.SessionManager;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class ProductRepository {
    private static final String SELECT = "select=*,categories(category_name)";
    private final SupabaseDatabaseService db = new SupabaseDatabaseService();
    private final SessionManager session;

    public ProductRepository(SessionManager session) { this.session = session; }

    public void getProducts(Callback<List<Product>> cb) {
        AppExecutors.get().io(() -> {
            try {
                JSONArray arr = db.select(token(), "products", SELECT + "&order=created_at.desc");
                deliver(arr, cb);
            } catch (Exception e) { err(cb, e, "Failed to load products"); }
        });
    }

    public void getProductsByCategory(long categoryId, Callback<List<Product>> cb) {
        AppExecutors.get().io(() -> {
            try {
                JSONArray arr = db.select(token(), "products", SELECT + "&category_id=eq." + categoryId);
                deliver(arr, cb);
            } catch (Exception e) { err(cb, e, "Failed to load products"); }
        });
    }

    public void getProduct(long id, Callback<Product> cb) {
        AppExecutors.get().io(() -> {
            try {
                JSONArray arr = db.select(token(), "products", SELECT + "&id=eq." + id);
                if (arr.length() == 0) { AppExecutors.get().main(() -> cb.onError("Product not found")); return; }
                Product p = Product.fromJson(arr.getJSONObject(0));
                AppExecutors.get().main(() -> cb.onSuccess(p));
            } catch (Exception e) { err(cb, e, "Failed to load product"); }
        });
    }

    public void addProduct(Product p, Callback<Product> cb) {
        AppExecutors.get().io(() -> {
            try {
                JSONArray arr = db.insert(token(), "products", p.toJson());
                Product saved = Product.fromJson(arr.getJSONObject(0));
                AppExecutors.get().main(() -> cb.onSuccess(saved));
            } catch (Exception e) { err(cb, e, "Failed to add product"); }
        });
    }

    public void updateProduct(Product p, Callback<Product> cb) {
        AppExecutors.get().io(() -> {
            try {
                JSONArray arr = db.update(token(), "products", "id", String.valueOf(p.getId()), p.toJson());
                Product saved = Product.fromJson(arr.getJSONObject(0));
                AppExecutors.get().main(() -> cb.onSuccess(saved));
            } catch (Exception e) { err(cb, e, "Failed to update product"); }
        });
    }

    public void deleteProduct(long id, Callback<Boolean> cb) {
        AppExecutors.get().io(() -> {
            try {
                db.delete(token(), "products", "id", String.valueOf(id));
                AppExecutors.get().main(() -> cb.onSuccess(true));
            } catch (Exception e) { err(cb, e, "Failed to delete product"); }
        });
    }

    private void deliver(JSONArray arr, Callback<List<Product>> cb) throws Exception {
        List<Product> list = new ArrayList<>();
        for (int i = 0; i < arr.length(); i++) list.add(Product.fromJson(arr.getJSONObject(i)));
        AppExecutors.get().main(() -> cb.onSuccess(list));
    }
    private String token() { return session.getAccessToken(); }
    private <T> void err(Callback<T> cb, Exception e, String fb) {
        String m = e.getMessage() != null ? e.getMessage() : fb;
        AppExecutors.get().main(() -> cb.onError(m));
    }
}
