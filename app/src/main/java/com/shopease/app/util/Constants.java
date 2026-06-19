package com.shopease.app.util;

public final class Constants {
    private Constants() {}

    public static final String ROLE_CUSTOMER = "customer";
    public static final String ROLE_ADMIN = "admin";
    public static final String PAYMENT_COD = "COD";

    public static final String PAY_PENDING = "Pending Collection";
    public static final String PAY_COLLECTED = "Collected";

    public static final String[] ORDER_STATUSES = {
        "Pending", "Processing", "Shipped", "Delivered", "Cancelled"
    };

    // Intent extras
    public static final String EXTRA_PRODUCT_ID = "extra_product_id";
    public static final String EXTRA_ORDER_ID = "extra_order_id";
    public static final String EXTRA_USER_ID = "extra_user_id";
}
