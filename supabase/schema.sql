-- ============================================================
-- ShopEase Supabase PostgreSQL schema
-- Run this in Supabase Studio -> SQL Editor
-- ============================================================

-- Enable UUID generation
create extension if not exists "pgcrypto";

-- ---------- USERS (profile rows linked to Supabase Auth) ----------
-- Supabase Auth (auth.users) handles credentials. This table stores profile data.
create table if not exists public.users (
    id          uuid primary key references auth.users(id) on delete cascade,
    full_name   text not null,
    email       text not null unique,
    phone       text,
    role        text not null default 'customer' check (role in ('customer','admin')),
    created_at  timestamptz not null default now()
);

-- ---------- CATEGORIES ----------
create table if not exists public.categories (
    id            bigint generated always as identity primary key,
    category_name text not null unique
);

-- ---------- PRODUCTS ----------
create table if not exists public.products (
    id          bigint generated always as identity primary key,
    category_id bigint references public.categories(id) on delete set null,
    name        text not null,
    description text,
    price       numeric(10,2) not null default 0 check (price >= 0),
    stock       integer not null default 0 check (stock >= 0),
    image_url   text,
    created_at  timestamptz not null default now()
);

-- ---------- CART ITEMS ----------
create table if not exists public.cart_items (
    id         bigint generated always as identity primary key,
    user_id    uuid not null references public.users(id) on delete cascade,
    product_id bigint not null references public.products(id) on delete cascade,
    quantity   integer not null default 1 check (quantity > 0),
    unique (user_id, product_id)
);

-- ---------- ORDERS ----------
create table if not exists public.orders (
    id             bigint generated always as identity primary key,
    user_id        uuid not null references public.users(id) on delete cascade,
    address        text not null,
    city           text,
    payment_method text not null default 'COD',
    payment_status text not null default 'Pending Collection' check (payment_status in ('Pending Collection','Collected')),
    total_amount   numeric(10,2) not null default 0,
    order_status   text not null default 'Pending' check (order_status in ('Pending','Processing','Shipped','Delivered','Cancelled')),
    created_at     timestamptz not null default now()
);

-- ---------- ORDER ITEMS ----------
create table if not exists public.order_items (
    id         bigint generated always as identity primary key,
    order_id   bigint not null references public.orders(id) on delete cascade,
    product_id bigint references public.products(id) on delete set null,
    quantity   integer not null check (quantity > 0),
    unit_price numeric(10,2) not null
);

create index if not exists idx_products_category on public.products(category_id);
create index if not exists idx_cart_user on public.cart_items(user_id);
create index if not exists idx_orders_user on public.orders(user_id);
create index if not exists idx_order_items_order on public.order_items(order_id);

-- ============================================================
-- Row Level Security (RLS)
-- ============================================================
alter table public.users enable row level security;
alter table public.categories enable row level security;
alter table public.products enable row level security;
alter table public.cart_items enable row level security;
alter table public.orders enable row level security;
alter table public.order_items enable row level security;

-- helper: is the current user an admin?
create or replace function public.is_admin() returns boolean
language sql stable security definer set search_path = public as $$
  select exists(select 1 from public.users u where u.id = auth.uid() and u.role = 'admin');
$$;

-- USERS policies
create policy users_select_self_or_admin on public.users
  for select using (auth.uid() = id or public.is_admin());
create policy users_insert_self on public.users
  for insert with check (auth.uid() = id);
create policy users_update_self_or_admin on public.users
  for update using (auth.uid() = id or public.is_admin());

-- CATEGORIES: everyone authenticated can read, only admin writes
create policy categories_read on public.categories for select using (auth.role() = 'authenticated');
create policy categories_admin_write on public.categories for all using (public.is_admin()) with check (public.is_admin());

-- PRODUCTS: read for authenticated, write for admin
create policy products_read on public.products for select using (auth.role() = 'authenticated');
create policy products_admin_write on public.products for all using (public.is_admin()) with check (public.is_admin());

-- CART: each user manages only their own rows
create policy cart_owner on public.cart_items for all using (auth.uid() = user_id) with check (auth.uid() = user_id);

-- ORDERS: owner can read/insert; admin can read/update all
create policy orders_owner_select on public.orders for select using (auth.uid() = user_id or public.is_admin());
create policy orders_owner_insert on public.orders for insert with check (auth.uid() = user_id);
create policy orders_admin_update on public.orders for update using (public.is_admin()) with check (public.is_admin());

-- ORDER ITEMS: visible to order owner or admin
create policy order_items_select on public.order_items for select using (
  public.is_admin() or exists (select 1 from public.orders o where o.id = order_id and o.user_id = auth.uid())
);
create policy order_items_insert on public.order_items for insert with check (
  exists (select 1 from public.orders o where o.id = order_id and o.user_id = auth.uid())
);

-- ============================================================
-- Trigger: auto-create a profile row when a new auth user signs up
-- ============================================================
create or replace function public.handle_new_user() returns trigger
language plpgsql security definer set search_path = public as $$
begin
  insert into public.users (id, full_name, email, phone, role)
  values (new.id,
          coalesce(new.raw_user_meta_data->>'full_name',''),
          new.email,
          coalesce(new.raw_user_meta_data->>'phone',''),
          coalesce(new.raw_user_meta_data->>'role','customer'))
  on conflict (id) do nothing;
  return new;
end; $$;

drop trigger if exists on_auth_user_created on auth.users;
create trigger on_auth_user_created
  after insert on auth.users
  for each row execute function public.handle_new_user();
