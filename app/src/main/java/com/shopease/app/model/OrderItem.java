package com.shopease.app.model;

import org.json.JSONException;
import org.json.JSONObject;

public class OrderItem {
    private long id;
    private long orderId;
    private long productId;
    private int quantity;
    private double unitPrice;
    private String productName;

    public OrderItem() {}
    public OrderItem(long productId, int quantity, double unitPrice) {
        this.productId = productId; this.quantity = quantity; this.unitPrice = unitPrice;
    }

    public static OrderItem fromJson(JSONObject o) throws JSONException {
        OrderItem i = new OrderItem();
        i.id = o.optLong("id", 0);
        i.orderId = o.optLong("order_id", 0);
        i.productId = o.optLong("product_id", 0);
        i.quantity = o.optInt("quantity", 0);
        i.unitPrice = o.optDouble("unit_price", 0);
        JSONObject p = o.optJSONObject("products");
        if (p != null) i.productName = p.optString("name", "");
        return i;
    }

    public JSONObject toJson() throws JSONException {
        JSONObject o = new JSONObject();
        o.put("product_id", productId);
        o.put("quantity", quantity);
        o.put("unit_price", unitPrice);
        return o;
    }

    public double getLineTotal() { return unitPrice * quantity; }
    public long getId() { return id; }
    public long getProductId() { return productId; }
    public int getQuantity() { return quantity; }
    public double getUnitPrice() { return unitPrice; }
    public String getProductName() { return productName; }
    public void setOrderId(long id) { this.orderId = id; }
}
