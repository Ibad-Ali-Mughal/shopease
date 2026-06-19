package com.shopease.app.model;

import org.json.JSONException;
import org.json.JSONObject;

public class Category {
    private long id;
    private String categoryName;

    public Category() {}
    public Category(long id, String name) { this.id = id; this.categoryName = name; }

    public static Category fromJson(JSONObject o) throws JSONException {
        Category c = new Category();
        c.id = o.optLong("id", 0);
        c.categoryName = o.optString("category_name", "");
        return c;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String n) { this.categoryName = n; }

    @Override public String toString() { return categoryName; }
}
