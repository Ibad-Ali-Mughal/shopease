package com.shopease.app.util;

import android.content.Context;
import android.content.SharedPreferences;

import com.shopease.app.model.User;

/** Session management using SharedPreferences (access token + profile + role). */
public class SessionManager {
    private static final String PREF = "shopease_session";
    private static final String K_ACCESS = "access_token";
    private static final String K_REFRESH = "refresh_token";
    private static final String K_UID = "user_id";
    private static final String K_NAME = "full_name";
    private static final String K_EMAIL = "email";
    private static final String K_PHONE = "phone";
    private static final String K_ROLE = "role";

    private final SharedPreferences sp;

    public SessionManager(Context ctx) {
        sp = ctx.getApplicationContext().getSharedPreferences(PREF, Context.MODE_PRIVATE);
    }

    public void saveSession(String accessToken, String refreshToken, User u) {
        sp.edit()
            .putString(K_ACCESS, accessToken)
            .putString(K_REFRESH, refreshToken)
            .putString(K_UID, u.getId())
            .putString(K_NAME, u.getFullName())
            .putString(K_EMAIL, u.getEmail())
            .putString(K_PHONE, u.getPhone())
            .putString(K_ROLE, u.getRole())
            .apply();
    }

    public void updateProfile(String name, String phone) {
        sp.edit().putString(K_NAME, name).putString(K_PHONE, phone).apply();
    }

    public boolean isLoggedIn() { return getAccessToken() != null; }
    public String getAccessToken() { return sp.getString(K_ACCESS, null); }
    public String getRefreshToken() { return sp.getString(K_REFRESH, null); }
    public String getUserId() { return sp.getString(K_UID, ""); }
    public String getFullName() { return sp.getString(K_NAME, ""); }
    public String getEmail() { return sp.getString(K_EMAIL, ""); }
    public String getPhone() { return sp.getString(K_PHONE, ""); }
    public String getRole() { return sp.getString(K_ROLE, Constants.ROLE_CUSTOMER); }
    public boolean isAdmin() { return Constants.ROLE_ADMIN.equalsIgnoreCase(getRole()); }

    public void logout() { sp.edit().clear().apply(); }
}
