package com.shopease.app.data.network;

import androidx.annotation.Nullable;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

/**
 * Shared OkHttp client and helpers for talking to Supabase managed endpoints
 * (GoTrue auth, PostgREST database, Storage). No custom backend server is used.
 */
public class SupabaseClient {
    private static volatile SupabaseClient instance;
    private final OkHttpClient http;

    private SupabaseClient() {
        http = new OkHttpClient.Builder()
                .connectTimeout(20, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .build();
    }

    public static SupabaseClient get() {
        if (instance == null) {
            synchronized (SupabaseClient.class) {
                if (instance == null) instance = new SupabaseClient();
            }
        }
        return instance;
    }

    public OkHttpClient http() { return http; }

    /** Adds standard Supabase headers. Uses the anon key when accessToken is null. */
    public Request.Builder newRequest(@Nullable String accessToken) {
        String bearer = accessToken != null ? accessToken : SupabaseConfig.SUPABASE_ANON_KEY;
        return new Request.Builder()
                .addHeader("apikey", SupabaseConfig.SUPABASE_ANON_KEY)
                .addHeader("Authorization", "Bearer " + bearer);
    }

    public Response execute(Request request) throws IOException {
        return http.newCall(request).execute();
    }
}
