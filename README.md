# ShopEase – Mobile E-Commerce Application (Android + Supabase)

A complete Android e-commerce app built with **Java + XML** in Android Studio, using
**Supabase** as the only backend:

- **Supabase Auth (GoTrue)** – registration, login, password reset, sessions
- **Supabase PostgreSQL (PostgREST)** – all data storage
- **Supabase Storage** – product images

> No MySQL, SQLite, Firebase, PHP, Node.js, JDBC or custom backend server is used.
> The app talks directly to Supabase managed endpoints using OkHttp.

## Architecture (MVC + Repository)

```
View (Activities + XML)  ->  Repository  ->  Supabase Service (Auth/DB/Storage)  ->  Supabase Cloud
         ^                       |
         |                    Model (POJOs)
     Adapters (RecyclerView)
```

- **Model** – plain POJOs (`User`, `Product`, `Order`, ...).
- **View** – Activities + XML layouts + RecyclerView/CardView adapters.
- **Controller/Repository** – Repositories orchestrate calls; Supabase service classes perform network I/O.
- **Session** – `SessionManager` (SharedPreferences) stores access token + user profile + role.

## Package structure

```
com.shopease.app
├─ ShopEaseApp.java                 (Application + DI container)
├─ model/                           (POJOs)
├─ data/
│   ├─ network/                     (Supabase service classes)
│   │   ├─ SupabaseConfig.java
│   │   ├─ SupabaseClient.java
│   │   ├─ SupabaseAuthService.java
│   │   ├─ SupabaseDatabaseService.java
│   │   └─ SupabaseStorageService.java
│   └─ repository/                  (AuthRepository, ProductRepository, ...)
├─ util/                            (SessionManager, Validator, Constants, Callback, AppExecutors)
├─ adapter/                         (RecyclerView adapters)
└─ ui/
    ├─ SplashActivity.java
    ├─ auth/                        (Login, Register, ForgotPassword)
    ├─ customer/                    (Home, ProductDetail, Cart, Checkout, OrderHistory, Profile)
    └─ admin/                       (AdminLogin, Dashboard, ManageProducts, Add/Edit, Orders, Customers, Payments)
```

## Getting started

1. Create a Supabase project and run `supabase/schema.sql` then `supabase/seed_data.sql` (see `SUPABASE_SETUP.md`).
2. Open the project in Android Studio (Giraffe+).
3. Put your project URL and anon key in `SupabaseConfig.java`.
4. Run on an emulator/device (API 24+).

See `docs/ROADMAP.md` for the full build roadmap, `docs/ERD.md` for the data model, and `docs/NAVIGATION.md` for screen flow.
