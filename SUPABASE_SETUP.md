# Supabase Setup Guide – ShopEase

## 1. Create the project
1. Go to https://supabase.com → **New project**.
2. Note the **Project URL** (e.g. `https://abcdxyz.supabase.co`) and the **anon public** API key
   (Settings → API). These go into `SupabaseConfig.java`.

## 2. Create the database schema
1. Open **SQL Editor** in Supabase Studio.
2. Paste and run `supabase/schema.sql`. This creates tables, indexes, Row Level Security (RLS)
   policies, and an `auth.users` trigger that auto-creates a `public.users` profile row on sign-up.
3. Paste and run `supabase/seed_data.sql` for sample categories and products.

## 3. Configure Authentication
1. **Authentication → Providers → Email**: enable Email provider.
2. For quick testing, **Authentication → Settings**: turn OFF "Confirm email" so logins work immediately.
   (Re-enable for production.)
3. The app stores `full_name`, `phone`, and `role` in the auth user metadata at sign-up; the SQL
   trigger copies them into `public.users`.

## 4. Create the Admin user
Admins use the same Supabase Auth but with `role = 'admin'`.
1. **Authentication → Users → Add user** → create e.g. `admin@shopease.com` / a strong password.
2. In **SQL Editor** run:
   ```sql
   update public.users set role = 'admin' where email = 'admin@shopease.com';
   ```
   (If the profile row does not exist yet, insert it using the user id from Authentication → Users.)

## 5. Storage for product images
1. **Storage → Create bucket** named `product-images`, mark it **Public**.
2. Add policies (Storage → Policies) allowing public read and admin write, e.g.:
   ```sql
   create policy "public read product images" on storage.objects
     for select using (bucket_id = 'product-images');
   create policy "admin upload product images" on storage.objects
     for insert with check (bucket_id = 'product-images' and public.is_admin());
   ```
3. The public URL pattern is:
   `https://<project>.supabase.co/storage/v1/object/public/product-images/<filename>`
   Admins can paste this URL into the **Image URL** field, or use the in-app upload
   (`SupabaseStorageService.uploadProductImage`).

## 6. Wire the app
Edit `app/src/main/java/com/shopease/app/data/network/SupabaseConfig.java`:
```java
public static final String SUPABASE_URL = "https://YOUR-PROJECT.supabase.co";
public static final String SUPABASE_ANON_KEY = "YOUR-ANON-KEY";
public static final String STORAGE_BUCKET = "product-images";
```

## 7. Endpoints used by the app
| Concern | Endpoint |
|---|---|
| Sign up | `POST /auth/v1/signup` |
| Login | `POST /auth/v1/token?grant_type=password` |
| Forgot password | `POST /auth/v1/recover` |
| Update password | `PUT /auth/v1/user` |
| Tables (CRUD) | `/rest/v1/<table>` (PostgREST) |
| Storage upload | `POST /storage/v1/object/product-images/<file>` |

All requests send `apikey: <anon>` and `Authorization: Bearer <access_token or anon>`.
