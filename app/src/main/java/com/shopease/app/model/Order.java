package com.shopease.app.model;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class Order {
    private long id;
    private String userId;
    private String address;
    private String city;
    private String paymentMethod = "COD";
    private String paymentStatus = "Pending Collection";
    private double totalAmount;
    private String orderStatus = "Pending";
    private String createdAt;
    private String customerName; // joined from users
    private String customerPhone;
    private List<OrderItem> items = new ArrayList<>();

    public Order() {}

    public static Order fromJson(JSONObject o) throws JSONException {
        Order ord = new Order();
        ord.id = o.optLong("id", 0);
        ord.userId = o.optString("user_id", "");
        ord.address = o.optString("address", "");
        ord.city = o.optString("city", "");
        ord.paymentMethod = o.optString("payment_method", "COD");
        ord.paymentStatus = o.optString("payment_status", "Pending Collection");
        ord.totalAmount = o.optDouble("total_amount", 0);
        ord.orderStatus = o.optString("order_status", "Pending");
        ord.createdAt = o.optString("created_at", "");
        JSONObject u = o.optJSONObject("users");
        if (u != null) {
            ord.customerName = u.optString("full_name", "");
            ord.customerPhone = u.optString("phone", "");
        }
        JSONArray its = o.optJSONArray("order_items");
        if (its != null) {
            for (int k = 0; k < its.length(); k++) ord.items.add(OrderItem.fromJson(its.getJSONObject(k)));
        }
        return ord;
    }

    public long getId() { return id; }
    public String getUserId() { return userId; }
    public void setUserId(String u) { this.userId = u; }
    public String getAddress() { return address; }
    public void setAddress(String a) { this.address = a; }
    public String getCity() { return city; }
    public void setCity(String c) { this.city = c; }
    public String getPaymentMethod() { return paymentMethod; }
    public String getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(String s) { this.paymentStatus = s; }
    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double t) { this.totalAmount = t; }
    public String getOrderStatus() { return orderStatus; }
    public void setOrderStatus(String s) { this.orderStatus = s; }
    public String getCreatedAt() { return createdAt; }
    public String getCustomerName() { return customerName; }
    public String getCustomerPhone() { return customerPhone; }
    public List<OrderItem> getItems() { return items; }
    public void setItems(List<OrderItem> i) { this.items = i; }
}
