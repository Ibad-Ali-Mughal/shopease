package com.shopease.app.data.network;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;

import okhttp3.MediaType;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import okhttp3.ResponseBody;

/** Wraps Supabase Auth (GoTrue) endpoints. Runs synchronously; call from a background thread. */
public class SupabaseAuthService {
    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");
    private final SupabaseClient client = SupabaseClient.get();

    /** POST /auth/v1/signup  -> returns the auth response JSON (access_token, user, ...). */
    public JSONObject signUp(String email, String password, String fullName, String phone, String role) throws IOException, JSONException {
        JSONObject body = new JSONObject();
        body.put("email", email);
        body.put("password", password);
        JSONObject meta = new JSONObject();
        meta.put("full_name", fullName);
        meta.put("phone", phone);
        meta.put("role", role);
        body.put("data", meta);
        Request req = client.newRequest(null)
                .url(SupabaseConfig.AUTH_URL + "/signup")
                .post(RequestBody.create(body.toString(), JSON))
                .build();
        return executeForJson(req);
    }

    /** POST /auth/v1/token?grant_type=password -> returns access_token, refresh_token, user. */
    public JSONObject signIn(String email, String password) throws IOException, JSONException {
        JSONObject body = new JSONObject();
        body.put("email", email);
        body.put("password", password);
        Request req = client.newRequest(null)
                .url(SupabaseConfig.AUTH_URL + "/token?grant_type=password")
                .post(RequestBody.create(body.toString(), JSON))
                .build();
        return executeForJson(req);
    }

    /** POST /auth/v1/recover -> sends a password reset email. */
    public void recover(String email) throws IOException, JSONException {
        JSONObject body = new JSONObject();
        body.put("email", email);
        Request req = client.newRequest(null)
                .url(SupabaseConfig.AUTH_URL + "/recover")
                .post(RequestBody.create(body.toString(), JSON))
                .build();
        try (Response res = client.execute(req)) {
            if (!res.isSuccessful()) throw new IOException(errorMessage(res));
        }
    }

    /** PUT /auth/v1/user -> update the current user (e.g. change password). */
    public void updatePassword(String accessToken, String newPassword) throws IOException, JSONException {
        JSONObject body = new JSONObject();
        body.put("password", newPassword);
        Request req = client.newRequest(accessToken)
                .url(SupabaseConfig.AUTH_URL + "/user")
                .put(RequestBody.create(body.toString(), JSON))
                .build();
        try (Response res = client.execute(req)) {
            if (!res.isSuccessful()) throw new IOException(errorMessage(res));
        }
    }

    private JSONObject executeForJson(Request req) throws IOException, JSONException {
        try (Response res = client.execute(req)) {
            String bodyStr = res.body() != null ? res.body().string() : "";
            if (!res.isSuccessful()) {
                throw new IOException(parseAuthError(bodyStr, res.code()));
            }
            return new JSONObject(bodyStr);
        }
    }

    private String parseAuthError(String body, int code) {
        try {
            JSONObject o = new JSONObject(body);
            if (o.has("msg")) return o.getString("msg");
            if (o.has("error_description")) return o.getString("error_description");
            if (o.has("message")) return o.getString("message");
        } catch (JSONException ignored) {}
        return "Authentication failed (" + code + ")";
    }

    private String errorMessage(Response res) {
        try {
            ResponseBody b = res.body();
            return parseAuthError(b != null ? b.string() : "", res.code());
        } catch (IOException e) {
            return "Request failed (" + res.code() + ")";
        }
    }
}
