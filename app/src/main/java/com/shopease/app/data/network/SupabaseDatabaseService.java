package com.shopease.app.data.network;

import androidx.annotation.Nullable;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;

import okhttp3.HttpUrl;
import okhttp3.MediaType;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

/**
 * Thin wrapper over Supabase PostgREST (/rest/v1). Provides select/insert/update/delete.
 * All calls are synchronous; invoke them from a background thread (see repositories).
 */
public class SupabaseDatabaseService {
    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");
    private final SupabaseClient client = SupabaseClient.get();

    /**
     * GET /rest/v1/{table} with raw PostgREST query params.
     * @param rawQuery e.g. "select=*,categories(category_name)&order=created_at.desc"
     */
    public JSONArray select(String accessToken, String table, @Nullable String rawQuery) throws IOException, JSONException {
        String url = SupabaseConfig.REST_URL + "/" + table;
        if (rawQuery != null && !rawQuery.isEmpty()) url += "?" + rawQuery;
        Request req = client.newRequest(accessToken)
                .url(url)
                .get()
                .build();
        return executeArray(req);
    }

    /** Convenience builder that URL-encodes a single eq filter. */
    public JSONArray selectEq(String accessToken, String table, String select, String column, String value) throws IOException, JSONException {
        HttpUrl.Builder b = HttpUrl.parse(SupabaseConfig.REST_URL + "/" + table).newBuilder();
        b.addQueryParameter("select", select);
        b.addQueryParameter(column, "eq." + value);
        Request req = client.newRequest(accessToken).url(b.build()).get().build();
        return executeArray(req);
    }

    /** POST /rest/v1/{table} with Prefer: return=representation -> returns inserted rows. */
    public JSONArray insert(String accessToken, String table, JSONObject row) throws IOException, JSONException {
        Request req = client.newRequest(accessToken)
                .url(SupabaseConfig.REST_URL + "/" + table)
                .addHeader("Prefer", "return=representation")
                .post(RequestBody.create(row.toString(), JSON))
                .build();
        return executeArray(req);
    }

    public JSONArray insertMany(String accessToken, String table, JSONArray rows) throws IOException, JSONException {
        Request req = client.newRequest(accessToken)
                .url(SupabaseConfig.REST_URL + "/" + table)
                .addHeader("Prefer", "return=representation")
                .post(RequestBody.create(rows.toString(), JSON))
                .build();
        return executeArray(req);
    }

    /** PATCH /rest/v1/{table}?{column}=eq.{value} */
    public JSONArray update(String accessToken, String table, String column, String value, JSONObject changes) throws IOException, JSONException {
        HttpUrl.Builder b = HttpUrl.parse(SupabaseConfig.REST_URL + "/" + table).newBuilder();
        b.addQueryParameter(column, "eq." + value);
        Request req = client.newRequest(accessToken)
                .url(b.build())
                .addHeader("Prefer", "return=representation")
                .patch(RequestBody.create(changes.toString(), JSON))
                .build();
        return executeArray(req);
    }

    /** DELETE /rest/v1/{table}?{column}=eq.{value} */
    public void delete(String accessToken, String table, String column, String value) throws IOException, JSONException {
        HttpUrl.Builder b = HttpUrl.parse(SupabaseConfig.REST_URL + "/" + table).newBuilder();
        b.addQueryParameter(column, "eq." + value);
        Request req = client.newRequest(accessToken).url(b.build()).delete().build();
        try (Response res = client.execute(req)) {
            if (!res.isSuccessful()) throw new IOException(parseError(res));
        }
    }

    /** Returns a single aggregate count using Prefer: count=exact + head request. */
    public int count(String accessToken, String table, @Nullable String rawFilter) throws IOException {
        String url = SupabaseConfig.REST_URL + "/" + table + "?select=id";
        if (rawFilter != null && !rawFilter.isEmpty()) url += "&" + rawFilter;
        Request req = client.newRequest(accessToken)
                .url(url)
                .addHeader("Prefer", "count=exact")
                .head()
                .build();
        try (Response res = client.execute(req)) {
            if (!res.isSuccessful()) throw new IOException(parseError(res));
            String range = res.header("content-range"); // format: 0-24/137 or */137
            if (range != null && range.contains("/")) {
                String total = range.substring(range.indexOf('/') + 1);
                try { return Integer.parseInt(total.trim()); } catch (NumberFormatException ignored) {}
            }
            return 0;
        }
    }

    private JSONArray executeArray(Request req) throws IOException, JSONException {
        try (Response res = client.execute(req)) {
            String body = res.body() != null ? res.body().string() : "[]";
            if (!res.isSuccessful()) throw new IOException(parseBody(body, res.code()));
            if (body.trim().isEmpty()) return new JSONArray();
            if (body.trim().startsWith("{")) {
                JSONArray arr = new JSONArray();
                arr.put(new JSONObject(body));
                return arr;
            }
            return new JSONArray(body);
        }
    }

    private String parseError(Response res) {
        try { return parseBody(res.body() != null ? res.body().string() : "", res.code()); }
        catch (IOException e) { return "Request failed (" + res.code() + ")"; }
    }

    private String parseBody(String body, int code) {
        try {
            JSONObject o = new JSONObject(body);
            if (o.has("message")) return o.getString("message");
            if (o.has("hint")) return o.getString("hint");
        } catch (JSONException ignored) {}
        return "Database error (" + code + ")";
    }
}
