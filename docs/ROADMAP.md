# ShopEase – Implementation Roadmap

## Phase 0 – Backend (Supabase)
1. Create Supabase project; copy URL + anon key.
2. Run `schema.sql` (tables + RLS + auth trigger).
3. Run `seed_data.sql` (categories + products).
4. Create `product-images` storage bucket (public) + policies.
5. Create admin user and set `role='admin'`.

## Phase 1 – Project setup
1. New Android Studio project (Empty Views Activity, Java, min SDK 24).
2. Add Gradle dependencies (Material, RecyclerView, CardView, OkHttp, Glide).
3. Add INTERNET permission; create package structure.
4. Fill `SupabaseConfig` with URL + anon key.

## Phase 2 – Core infrastructure
1. `SupabaseClient` (shared OkHttpClient + base headers).
2. `SupabaseAuthService`, `SupabaseDatabaseService`, `SupabaseStorageService`.
3. `SessionManager` (SharedPreferences) + `Callback`, `AppExecutors`, `Validator`, `Constants`.
4. Model POJOs + JSON mappers.

## Phase 3 – Authentication
1. Splash routing by session/role.
2. Register / Login / Forgot Password / Logout.
3. Separate Admin Login with role verification.

## Phase 4 – Customer shopping
1. Home: products grid, search, category filter (RecyclerView + CardView).
2. Product detail + Add to Cart.
3. Cart: quantity +/-, remove, total.
4. Checkout (name/phone/address/city, COD) + order confirmation dialog.
5. Order history + statuses.
6. Profile: view/edit, change password, logout.

## Phase 5 – Admin panel
1. Dashboard stat cards (totals + revenue).
2. Product management (add/edit/delete/list) + image upload.
3. Order management (list/search/detail/update status).
4. Customer management (list/detail/order history).
5. Payment management (COD collection status).

## Phase 6 – Hardening
1. Form validation + error states + loading indicators.
2. RLS verification, edge cases (empty cart, out of stock).
3. UI polish (dark blue / white / light gray theme), comments, docs.

## Suggested timeline
| Week | Focus |
|---|---|
| 1 | Phase 0–2 |
| 2 | Phase 3–4 (customer) |
| 3 | Phase 5 (admin) |
| 4 | Phase 6 (polish + testing) |
