package com.shopease.app.util;

import android.text.TextUtils;
import android.util.Patterns;

/** Lightweight form validation helpers. */
public final class Validator {
    private Validator() {}

    public static boolean isEmail(String s) {
        return !TextUtils.isEmpty(s) && Patterns.EMAIL_ADDRESS.matcher(s).matches();
    }
    public static boolean isValidPassword(String s) {
        return s != null && s.length() >= 6;
    }
    public static boolean isNotEmpty(String s) {
        return s != null && !s.trim().isEmpty();
    }
    public static boolean isPhone(String s) {
        return s != null && s.replaceAll("[^0-9]", "").length() >= 7;
    }
}
