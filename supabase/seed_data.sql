-- ============================================================
-- ShopEase sample seed data
-- Run AFTER schema.sql. Create the admin auth user first (see SUPABASE_SETUP.md).
-- ============================================================

insert into public.categories (category_name) values
  ('Electronics'), ('Fashion'), ('Home & Kitchen'), ('Beauty'), ('Sports')
on conflict (category_name) do nothing;

insert into public.products (category_id, name, description, price, stock, image_url) values
  ((select id from public.categories where category_name='Electronics'), 'Wireless Earbuds Pro', 'Noise-cancelling Bluetooth 5.3 earbuds with 30h battery.', 79.99, 40, 'https://picsum.photos/seed/earbuds/600'),
  ((select id from public.categories where category_name='Electronics'), 'Smart Watch Series 6', '1.8" AMOLED, heart-rate + SpO2, 7-day battery.', 129.00, 25, 'https://picsum.photos/seed/watch/600'),
  ((select id from public.categories where category_name='Fashion'), 'Classic Denim Jacket', 'Unisex slim-fit denim jacket, washed blue.', 49.50, 60, 'https://picsum.photos/seed/jacket/600'),
  ((select id from public.categories where category_name='Home & Kitchen'), 'Ceramic Coffee Mug Set', 'Set of 4 matte ceramic mugs, 350ml each.', 24.99, 100, 'https://picsum.photos/seed/mugs/600'),
  ((select id from public.categories where category_name='Beauty'), 'Vitamin C Serum', 'Brightening face serum, 30ml, dermatologist tested.', 18.75, 80, 'https://picsum.photos/seed/serum/600'),
  ((select id from public.categories where category_name='Sports'), 'Yoga Mat Premium', 'Non-slip TPE mat, 6mm thick, eco-friendly.', 32.00, 50, 'https://picsum.photos/seed/yoga/600');
