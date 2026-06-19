package com.shopease.app.model;

import org.json.JSONException;
import org.json.JSONObject;

public class CartItem {
    private long id;
    private String userId;
    private long productId;
    private int quantity;
    private Product product; // joined product

    public CartItem() {}

    public static CartItem fromJson(JSONObject o) throws JSONException {
        CartItem c = new CartItem();
        c.id = o.optLong("id", 0);
        c.userId = o.optString("user_id", "");
        c.productId = o.optLong("product_id", 0);
        c.quantity = o.optInt("quantity", 1);
        JSONObject p = o.optJSONObject("products");
        if (p != null) c.product = Product.fromJson(p);
        return c;
    }

    public double getLineTotal() { return product != null ? product.getPrice() * quantity : 0; }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public String getUserId() { return userId; }
    public void setUserId(String u) { this.userId = u; }
    public long getProductId() { return productId; }
    public void setProductId(long p) { this.productId = p; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int q) { this.quantity = q; }
    public Product getProduct() { return product; }
    public void setProduct(Product p) { this.product = p; }
}
