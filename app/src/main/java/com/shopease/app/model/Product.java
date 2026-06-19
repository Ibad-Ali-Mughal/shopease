package com.shopease.app.model;

import org.json.JSONException;
import org.json.JSONObject;

public class Product {
    private long id;
    private long categoryId;
    private String categoryName;
    private String name;
    private String description;
    private double price;
    private int stock;
    private String imageUrl;
    private String createdAt;

    public Product() {}

    public static Product fromJson(JSONObject o) throws JSONException {
        Product p = new Product();
        p.id = o.optLong("id", 0);
        p.categoryId = o.optLong("category_id", 0);
        p.name = o.optString("name", "");
        p.description = o.optString("description", "");
        p.price = o.optDouble("price", 0);
        p.stock = o.optInt("stock", 0);
        p.imageUrl = o.optString("image_url", "");
        p.createdAt = o.optString("created_at", "");
        // PostgREST embedded resource: categories(category_name)
        JSONObject cat = o.optJSONObject("categories");
        if (cat != null) p.categoryName = cat.optString("category_name", "");
        return p;
    }

    public JSONObject toJson() throws JSONException {
        JSONObject o = new JSONObject();
        o.put("name", name);
        o.put("description", description);
        o.put("price", price);
        o.put("stock", stock);
        o.put("image_url", imageUrl);
        if (categoryId > 0) o.put("category_id", categoryId);
        return o;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public long getCategoryId() { return categoryId; }
    public void setCategoryId(long c) { this.categoryId = c; }
    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String c) { this.categoryName = c; }
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
    public String getDescription() { return description; }
    public void setDescription(String d) { this.description = d; }
    public double getPrice() { return price; }
    public void setPrice(double p) { this.price = p; }
    public int getStock() { return stock; }
    public void setStock(int s) { this.stock = s; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String u) { this.imageUrl = u; }
    public String getCreatedAt() { return createdAt; }
}
