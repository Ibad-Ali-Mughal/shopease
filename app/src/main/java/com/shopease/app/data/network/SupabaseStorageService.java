package com.shopease.app.data.network;

import java.io.IOException;

import okhttp3.MediaType;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

/** Uploads product images to Supabase Storage and returns the public URL. */
public class SupabaseStorageService {
    private final SupabaseClient client = SupabaseClient.get();

    /**
     * POST /storage/v1/object/{bucket}/{fileName}
     * @return the public URL for the uploaded object.
     */
    public String uploadProductImage(String accessToken, String fileName, byte[] bytes, String mimeType) throws IOException {
        MediaType type = MediaType.parse(mimeType != null ? mimeType : "image/jpeg");
        String url = SupabaseConfig.STORAGE_URL + "/object/" + SupabaseConfig.STORAGE_BUCKET + "/" + fileName;
        Request req = client.newRequest(accessToken)
                .url(url)
                .addHeader("x-upsert", "true")
                .post(RequestBody.create(bytes, type))
                .build();
        try (Response res = client.execute(req)) {
            if (!res.isSuccessful()) {
                String msg = res.body() != null ? res.body().string() : "";
                throw new IOException("Image upload failed (" + res.code() + "): " + msg);
            }
            return SupabaseConfig.publicImageUrl(fileName);
        }
    }
}
