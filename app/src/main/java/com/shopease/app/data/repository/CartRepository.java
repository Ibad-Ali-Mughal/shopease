package com.shopease.app.data.repository;

import com.shopease.app.data.network.SupabaseDatabaseService;
import com.shopease.app.model.CartItem;
import com.shopease.app.util.AppExecutors;
import com.shopease.app.util.Callback;
import com.shopease.app.util.SessionManager;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class CartRepository {
    private static final String SELECT = "select=*,products(*,categories(category_name))";
    private final SupabaseDatabaseService db = new SupabaseDatabaseService();
    private final SessionManager session;

    public CartRepository(SessionManager session) { this.session = session; }

    public void getCart(Callback<List<CartItem>> cb) {
        AppExecutors.get().io(() -> {
            try {
                JSONArray arr = db.select(token(), "cart_items", SELECT + "&user_id=eq." + uid() + "&order=id.asc");
                List<CartItem> list = new ArrayList<>();
                for (int i = 0; i < arr.length(); i++) list.add(CartItem.fromJson(arr.getJSONObject(i)));
                AppExecutors.get().main(() -> cb.onSuccess(list));
            } catch (Exception e) { err(cb, e, "Failed to load cart"); }
        });
    }

    /** Adds a product or increments quantity if it already exists for the user. */
    public void addToCart(long productId, int qty, Callback<Boolean> cb) {
        AppExecutors.get().io(() -> {
            try {
                JSONArray existing = db.select(token(), "cart_items",
                        "select=id,quantity&user_id=eq." + uid() + "&product_id=eq." + productId);
                if (existing.length() > 0) {
                    JSONObject row = existing.getJSONObject(0);
                    int newQty = row.optInt("quantity", 1) + qty;
                    JSONObject ch = new JSONObject().put("quantity", newQty);
                    db.update(token(), "cart_items", "id", String.valueOf(row.optLong("id")), ch);
                } else {
                    JSONObject row = new JSONObject();
                    row.put("user_id", uid());
                    row.put("product_id", productId);
                    row.put("quantity", qty);
                    db.insert(token(), "cart_items", row);
                }
                AppExecutors.get().main(() -> cb.onSuccess(true));
            } catch (Exception e) { err(cb, e, "Failed to add to cart"); }
        });
    }

    public void updateQuantity(long cartItemId, int quantity, Callback<Boolean> cb) {
        AppExecutors.get().io(() -> {
            try {
                if (quantity <= 0) {
                    db.delete(token(), "cart_items", "id", String.valueOf(cartItemId));
                } else {
                    db.update(token(), "cart_items", "id", String.valueOf(cartItemId), new JSONObject().put("quantity", quantity));
                }
                AppExecutors.get().main(() -> cb.onSuccess(true));
            } catch (Exception e) { err(cb, e, "Failed to update cart"); }
        });
    }

    public void removeItem(long cartItemId, Callback<Boolean> cb) {
        AppExecutors.get().io(() -> {
            try {
                db.delete(token(), "cart_items", "id", String.valueOf(cartItemId));
                AppExecutors.get().main(() -> cb.onSuccess(true));
            } catch (Exception e) { err(cb, e, "Failed to remove item"); }
        });
    }

    public void clearCart(Callback<Boolean> cb) {
        AppExecutors.get().io(() -> {
            try {
                db.delete(token(), "cart_items", "user_id", uid());
                AppExecutors.get().main(() -> cb.onSuccess(true));
            } catch (Exception e) { err(cb, e, "Failed to clear cart"); }
        });
    }

    private String token() { return session.getAccessToken(); }
    private String uid() { return session.getUserId(); }
    private <T> void err(Callback<T> cb, Exception e, String fb) {
        String m = e.getMessage() != null ? e.getMessage() : fb;
        AppExecutors.get().main(() -> cb.onError(m));
    }
}
