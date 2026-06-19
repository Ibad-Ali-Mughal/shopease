package com.shopease.app.adapter;

import android.content.Context;
import androidx.core.content.ContextCompat;
import com.shopease.app.R;

/** Maps an order status string to a color resource for status chips. */
public final class StatusColors {
    private StatusColors() {}
    public static int forStatus(Context ctx, String status) {
        int res;
        switch (status == null ? "" : status) {
            case "Processing": res = R.color.status_processing; break;
            case "Shipped": res = R.color.status_shipped; break;
            case "Delivered": res = R.color.status_delivered; break;
            case "Cancelled": res = R.color.status_cancelled; break;
            default: res = R.color.status_pending; break;
        }
        return ContextCompat.getColor(ctx, res);
    }
}
