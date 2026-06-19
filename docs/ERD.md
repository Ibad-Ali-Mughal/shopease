# ShopEase – Entity Relationship Description

## Entities & relationships
- **users** (1) ——< **orders** (many)   : a user places many orders.
- **users** (1) ——< **cart_items** (many): a user has many cart items.
- **categories** (1) ——< **products** (many): a category groups many products.
- **products** (1) ——< **cart_items** (many).
- **products** (1) ——< **order_items** (many).
- **orders** (1) ——< **order_items** (many): an order contains many line items.

## Diagram
```mermaid
erDiagram
    users ||--o{ orders : places
    users ||--o{ cart_items : has
    categories ||--o{ products : groups
    products ||--o{ cart_items : in
    products ||--o{ order_items : in
    orders ||--o{ order_items : contains

    users {
      uuid id PK
      text full_name
      text email
      text phone
      text role
      timestamptz created_at
    }
    categories {
      bigint id PK
      text category_name
    }
    products {
      bigint id PK
      bigint category_id FK
      text name
      text description
      numeric price
      int stock
      text image_url
      timestamptz created_at
    }
    cart_items {
      bigint id PK
      uuid user_id FK
      bigint product_id FK
      int quantity
    }
    orders {
      bigint id PK
      uuid user_id FK
      text address
      text city
      text payment_method
      text payment_status
      numeric total_amount
      text order_status
      timestamptz created_at
    }
    order_items {
      bigint id PK
      bigint order_id FK
      bigint product_id FK
      int quantity
      numeric unit_price
    }
```

## Notes
- `users.id` is the same UUID as Supabase `auth.users.id`.
- `order_status` enum: Pending, Processing, Shipped, Delivered, Cancelled.
- `payment_method` is always `COD`; `payment_status`: Pending Collection / Collected.
