package com.shopease.app.data.network;

/**
 * Central Supabase configuration.
 * Replace the placeholders with values from Supabase Studio -> Settings -> API.
 */
public final class SupabaseConfig {
    private SupabaseConfig() {}

    public static final String SUPABASE_URL = "https://gmksoxkvwvliudgxfgow.supabase.co";
    public static final String SUPABASE_ANON_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6Imdta3NveGt2d3ZsaXVkZ3hmZ293Iiwicm9sZSI6ImFub24iLCJpYXQiOjE3ODE2MTcwMDUsImV4cCI6MjA5NzE5MzAwNX0.zlNGZLdpSAxClqlLR_25BlvuHjcXoCVoOqH-gU5xbK8";
    public static final String STORAGE_BUCKET = "product-images";

    public static final String AUTH_URL = SUPABASE_URL + "/auth/v1";
    public static final String REST_URL = SUPABASE_URL + "/rest/v1";
    public static final String STORAGE_URL = SUPABASE_URL + "/storage/v1";

    public static String publicImageUrl(String fileName) {
        return STORAGE_URL + "/object/public/" + STORAGE_BUCKET + "/" + fileName;
    }
}
