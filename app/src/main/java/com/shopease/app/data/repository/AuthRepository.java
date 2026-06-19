package com.shopease.app.data.repository;

import com.shopease.app.data.network.SupabaseAuthService;
import com.shopease.app.data.network.SupabaseDatabaseService;
import com.shopease.app.model.User;
import com.shopease.app.util.AppExecutors;
import com.shopease.app.util.Callback;
import com.shopease.app.util.Constants;
import com.shopease.app.util.SessionManager;

import org.json.JSONArray;
import org.json.JSONObject;

/** Handles registration, login (customer + admin), forgot password and logout via Supabase Auth. */
public class AuthRepository {
    private final SupabaseAuthService auth = new SupabaseAuthService();
    private final SupabaseDatabaseService db = new SupabaseDatabaseService();
    private final SessionManager session;

    public AuthRepository(SessionManager session) { this.session = session; }

    public void register(String name, String phone, String email, String password, Callback<User> cb) {
        AppExecutors.get().io(() -> {
            try {
                JSONObject res = auth.signUp(email, password, name, phone, Constants.ROLE_CUSTOMER);
                String accessToken = res.optString("access_token", null);
                JSONObject userObj = res.optJSONObject("user");
                String uid = userObj != null ? userObj.optString("id") : "";
                User u = new User();
                u.setId(uid); u.setFullName(name); u.setEmail(email); u.setPhone(phone); u.setRole(Constants.ROLE_CUSTOMER);
                if (accessToken != null && !accessToken.isEmpty()) {
                    session.saveSession(accessToken, res.optString("refresh_token", ""), u);
                }
                AppExecutors.get().main(() -> cb.onSuccess(u));
            } catch (Exception e) {
                fail(cb, e);
            }
        });
    }

    public void login(String email, String password, Callback<User> cb) {
        loginWithRole(email, password, null, cb);
    }

    /** Logs in and (optionally) verifies the profile role (used by the admin login screen). */
    public void loginWithRole(String email, String password, String requiredRole, Callback<User> cb) {
        AppExecutors.get().io(() -> {
            try {
                JSONObject res = auth.signIn(email, password);
                String accessToken = res.optString("access_token");
                String refresh = res.optString("refresh_token", "");
                JSONObject userObj = res.optJSONObject("user");
                String uid = userObj != null ? userObj.optString("id") : "";

                // Fetch profile row to obtain role + names
                JSONArray rows = db.selectEq(accessToken, "users", "*", "id", uid);
                User u;
                if (rows.length() > 0) {
                    u = User.fromJson(rows.getJSONObject(0));
                } else {
                    u = new User(); u.setId(uid); u.setEmail(email); u.setRole(Constants.ROLE_CUSTOMER);
                }
                if (requiredRole != null && !requiredRole.equalsIgnoreCase(u.getRole())) {
                    AppExecutors.get().main(() -> cb.onError("This account is not authorized as " + requiredRole + "."));
                    return;
                }
                session.saveSession(accessToken, refresh, u);
                AppExecutors.get().main(() -> cb.onSuccess(u));
            } catch (Exception e) {
                fail(cb, e);
            }
        });
    }

    public void forgotPassword(String email, Callback<Boolean> cb) {
        AppExecutors.get().io(() -> {
            try {
                auth.recover(email);
                AppExecutors.get().main(() -> cb.onSuccess(true));
            } catch (Exception e) { fail(cb, e); }
        });
    }

    public void changePassword(String newPassword, Callback<Boolean> cb) {
        AppExecutors.get().io(() -> {
            try {
                auth.updatePassword(session.getAccessToken(), newPassword);
                AppExecutors.get().main(() -> cb.onSuccess(true));
            } catch (Exception e) { fail(cb, e); }
        });
    }

    public void logout() { session.logout(); }

    private <T> void fail(Callback<T> cb, Exception e) {
        String msg = e.getMessage() != null ? e.getMessage() : "Something went wrong";
        AppExecutors.get().main(() -> cb.onError(msg));
    }
}
