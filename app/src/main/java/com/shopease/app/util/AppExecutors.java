package com.shopease.app.util;

import android.os.Handler;
import android.os.Looper;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Simple executor: background work pool + main-thread handler. */
public class AppExecutors {
    private static final AppExecutors INSTANCE = new AppExecutors();
    private final ExecutorService io = Executors.newFixedThreadPool(4);
    private final Handler main = new Handler(Looper.getMainLooper());

    public static AppExecutors get() { return INSTANCE; }
    public void io(Runnable r) { io.execute(r); }
    public void main(Runnable r) { main.post(r); }
}
