package com.shopease.app.data.repository;

import com.shopease.app.data.network.SupabaseDatabaseService;
import com.shopease.app.model.CartItem;
import com.shopease.app.model.DashboardStats;
import com.shopease.app.model.Order;
import com.shopease.app.model.OrderItem;
import com.shopease.app.util.AppExecutors;
import com.shopease.app.util.Callback;
import com.shopease.app.util.Constants;
import com.shopease.app.util.SessionManager;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class OrderRepository {
    private static final String SELECT_FULL =
            "select=*,users(full_name,phone),order_items(*,products(name))";
    private final SupabaseDatabaseService db = new SupabaseDatabaseService();
    private final SessionManager session;

    public OrderRepository(SessionManager session) { this.session = session; }

    /**
     * Places an order: inserts the order, inserts order_items from the cart, then clears the cart.
     * Returns the created Order (with id + created_at).
     */
    public void placeOrder(String address, String city, List<CartItem> cart, Callback<Order> cb) {
        AppExecutors.get().io(() -> {
            try {
                double total = 0;
                for (CartItem c : cart) total += c.getLineTotal();

                JSONObject orderJson = new JSONObject();
                orderJson.put("user_id", session.getUserId());
                orderJson.put("address", address);
                orderJson.put("city", city);
                orderJson.put("payment_method", Constants.PAYMENT_COD);
                orderJson.put("payment_status", Constants.PAY_PENDING);
                orderJson.put("total_amount", total);
                orderJson.put("order_status", "Pending");

                JSONArray created = db.insert(token(), "orders", orderJson);
                Order order = Order.fromJson(created.getJSONObject(0));

                JSONArray items = new JSONArray();
                for (CartItem c : cart) {
                    OrderItem oi = new OrderItem(c.getProductId(), c.getQuantity(),
                            c.getProduct() != null ? c.getProduct().getPrice() : 0);
                    JSONObject row = oi.toJson();
                    row.put("order_id", order.getId());
                    items.put(row);
                }
                if (items.length() > 0) db.insertMany(token(), "order_items", items);

                // Clear cart
                db.delete(token(), "cart_items", "user_id", session.getUserId());

                AppExecutors.get().main(() -> cb.onSuccess(order));
            } catch (Exception e) { err(cb, e, "Failed to place order"); }
        });
    }

    /** Customer: own order history. */
    public void getMyOrders(Callback<List<Order>> cb) {
        AppExecutors.get().io(() -> {
            try {
                JSONArray arr = db.select(token(), "orders",
                        SELECT_FULL + "&user_id=eq." + session.getUserId() + "&order=created_at.desc");
                deliver(arr, cb);
            } catch (Exception e) { err(cb, e, "Failed to load orders"); }
        });
    }

    /** Admin: all orders. */
    public void getAllOrders(Callback<List<Order>> cb) {
        AppExecutors.get().io(() -> {
            try {
                JSONArray arr = db.select(token(), "orders", SELECT_FULL + "&order=created_at.desc");
                deliver(arr, cb);
            } catch (Exception e) { err(cb, e, "Failed to load orders"); }
        });
    }

    /** Admin: orders for a specific customer. */
    public void getOrdersForUser(String userId, Callback<List<Order>> cb) {
        AppExecutors.get().io(() -> {
            try {
                JSONArray arr = db.select(token(), "orders",
                        SELECT_FULL + "&user_id=eq." + userId + "&order=created_at.desc");
                deliver(arr, cb);
            } catch (Exception e) { err(cb, e, "Failed to load orders"); }
        });
    }

    public void updateOrderStatus(long orderId, String status, Callback<Boolean> cb) {
        AppExecutors.get().io(() -> {
            try {
                db.update(token(), "orders", "id", String.valueOf(orderId),
                        new JSONObject().put("order_status", status));
                AppExecutors.get().main(() -> cb.onSuccess(true));
            } catch (Exception e) { err(cb, e, "Failed to update status"); }
        });
    }

    public void updatePaymentStatus(long orderId, String paymentStatus, Callback<Boolean> cb) {
        AppExecutors.get().io(() -> {
            try {
                db.update(token(), "orders", "id", String.valueOf(orderId),
                        new JSONObject().put("payment_status", paymentStatus));
                AppExecutors.get().main(() -> cb.onSuccess(true));
            } catch (Exception e) { err(cb, e, "Failed to update payment"); }
        });
    }

    /** Admin dashboard aggregates. */
    public void getDashboardStats(Callback<DashboardStats> cb) {
        AppExecutors.get().io(() -> {
            try {
                DashboardStats s = new DashboardStats();
                s.totalProducts = db.count(token(), "products", null);
                s.totalCustomers = db.count(token(), "users", "role=eq." + Constants.ROLE_CUSTOMER);
                s.totalOrders = db.count(token(), "orders", null);
                s.pendingOrders = db.count(token(), "orders", "order_status=eq.Pending");
                s.deliveredOrders = db.count(token(), "orders", "order_status=eq.Delivered");
                JSONArray totals = db.select(token(), "orders", "select=total_amount");
                double rev = 0;
                for (int i = 0; i < totals.length(); i++) rev += totals.getJSONObject(i).optDouble("total_amount", 0);
                s.totalRevenue = rev;
                AppExecutors.get().main(() -> cb.onSuccess(s));
            } catch (Exception e) { err(cb, e, "Failed to load dashboard"); }
        });
    }

    private void deliver(JSONArray arr, Callback<List<Order>> cb) throws Exception {
        List<Order> list = new ArrayList<>();
        for (int i = 0; i < arr.length(); i++) list.add(Order.fromJson(arr.getJSONObject(i)));
        AppExecutors.get().main(() -> cb.onSuccess(list));
    }
    private String token() { return session.getAccessToken(); }
    private <T> void err(Callback<T> cb, Exception e, String fb) {
        String m = e.getMessage() != null ? e.getMessage() : fb;
        AppExecutors.get().main(() -> cb.onError(m));
    }
}
