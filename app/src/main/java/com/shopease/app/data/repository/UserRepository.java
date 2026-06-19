package com.shopease.app.data.repository;

import com.shopease.app.data.network.SupabaseDatabaseService;
import com.shopease.app.model.User;
import com.shopease.app.util.AppExecutors;
import com.shopease.app.util.Callback;
import com.shopease.app.util.Constants;
import com.shopease.app.util.SessionManager;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class UserRepository {
    private final SupabaseDatabaseService db = new SupabaseDatabaseService();
    private final SessionManager session;

    public UserRepository(SessionManager session) { this.session = session; }

    /** Admin: list all customers. */
    public void getCustomers(Callback<List<User>> cb) {
        AppExecutors.get().io(() -> {
            try {
                JSONArray arr = db.select(token(), "users",
                        "select=*&role=eq." + Constants.ROLE_CUSTOMER + "&order=created_at.desc");
                List<User> list = new ArrayList<>();
                for (int i = 0; i < arr.length(); i++) list.add(User.fromJson(arr.getJSONObject(i)));
                AppExecutors.get().main(() -> cb.onSuccess(list));
            } catch (Exception e) { err(cb, e, "Failed to load customers"); }
        });
    }

    public void updateProfile(String name, String phone, Callback<Boolean> cb) {
        AppExecutors.get().io(() -> {
            try {
                JSONObject ch = new JSONObject();
                ch.put("full_name", name);
                ch.put("phone", phone);
                db.update(token(), "users", "id", session.getUserId(), ch);
                session.updateProfile(name, phone);
                AppExecutors.get().main(() -> cb.onSuccess(true));
            } catch (Exception e) { err(cb, e, "Failed to update profile"); }
        });
    }

    private String token() { return session.getAccessToken(); }
    private <T> void err(Callback<T> cb, Exception e, String fb) {
        String m = e.getMessage() != null ? e.getMessage() : fb;
        AppExecutors.get().main(() -> cb.onError(m));
    }
}
