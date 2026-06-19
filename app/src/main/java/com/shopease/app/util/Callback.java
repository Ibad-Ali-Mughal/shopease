package com.shopease.app.util;

/** Generic async callback delivered on the main thread. */
public interface Callback<T> {
    void onSuccess(T result);
    void onError(String message);
}
