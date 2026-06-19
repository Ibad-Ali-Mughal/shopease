package com.shopease.app;

import android.app.Application;

import com.shopease.app.data.repository.AuthRepository;
import com.shopease.app.data.repository.CartRepository;
import com.shopease.app.data.repository.CategoryRepository;
import com.shopease.app.data.repository.OrderRepository;
import com.shopease.app.data.repository.ProductRepository;
import com.shopease.app.data.repository.UserRepository;
import com.shopease.app.util.SessionManager;

/** Application-level lightweight DI container for repositories + session. */
public class ShopEaseApp extends Application {
    private static ShopEaseApp instance;

    private SessionManager session;
    private AuthRepository authRepository;
    private ProductRepository productRepository;
    private CategoryRepository categoryRepository;
    private CartRepository cartRepository;
    private OrderRepository orderRepository;
    private UserRepository userRepository;

    @Override public void onCreate() {
        super.onCreate();
        instance = this;
        session = new SessionManager(this);
        authRepository = new AuthRepository(session);
        productRepository = new ProductRepository(session);
        categoryRepository = new CategoryRepository(session);
        cartRepository = new CartRepository(session);
        orderRepository = new OrderRepository(session);
        userRepository = new UserRepository(session);
    }

    public static ShopEaseApp get() { return instance; }
    public SessionManager session() { return session; }
    public AuthRepository auth() { return authRepository; }
    public ProductRepository products() { return productRepository; }
    public CategoryRepository categories() { return categoryRepository; }
    public CartRepository cart() { return cartRepository; }
    public OrderRepository orders() { return orderRepository; }
    public UserRepository users() { return userRepository; }
}
