package com.shopease.app.data.repository;

import com.shopease.app.data.network.SupabaseDatabaseService;
import com.shopease.app.model.Category;
import com.shopease.app.util.AppExecutors;
import com.shopease.app.util.Callback;
import com.shopease.app.util.SessionManager;

import org.json.JSONArray;

import java.util.ArrayList;
import java.util.List;

public class CategoryRepository {
    private final SupabaseDatabaseService db = new SupabaseDatabaseService();
    private final SessionManager session;

    public CategoryRepository(SessionManager session) { this.session = session; }

    public void getCategories(Callback<List<Category>> cb) {
        AppExecutors.get().io(() -> {
            try {
                JSONArray arr = db.select(session.getAccessToken(), "categories", "select=*&order=category_name.asc");
                List<Category> list = new ArrayList<>();
                for (int i = 0; i < arr.length(); i++) list.add(Category.fromJson(arr.getJSONObject(i)));
                AppExecutors.get().main(() -> cb.onSuccess(list));
            } catch (Exception e) {
                AppExecutors.get().main(() -> cb.onError(msg(e)));
            }
        });
    }

    private String msg(Exception e) { return e.getMessage() != null ? e.getMessage() : "Failed to load categories"; }
}
