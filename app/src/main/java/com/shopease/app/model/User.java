package com.shopease.app.model;

import org.json.JSONException;
import org.json.JSONObject;

/** Profile model. Mirrors the public.users table (id == Supabase auth uid). */
public class User {
    private String id;
    private String fullName;
    private String email;
    private String phone;
    private String role;       // customer | admin
    private String createdAt;

    public User() {}

    public static User fromJson(JSONObject o) throws JSONException {
        User u = new User();
        u.id = o.optString("id", "");
        u.fullName = o.optString("full_name", "");
        u.email = o.optString("email", "");
        u.phone = o.optString("phone", "");
        u.role = o.optString("role", "customer");
        u.createdAt = o.optString("created_at", "");
        return u;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
    public boolean isAdmin() { return "admin".equalsIgnoreCase(role); }
}
