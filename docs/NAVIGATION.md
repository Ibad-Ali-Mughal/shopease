# ShopEase – Navigation Flow

```mermaid
flowchart TD
    Splash[SplashActivity] -->|session + role=customer| Home[HomeActivity]
    Splash -->|session + role=admin| Dash[AdminDashboardActivity]
    Splash -->|no session| Login[LoginActivity]

    Login --> Register[RegisterActivity]
    Login --> Forgot[ForgotPasswordActivity]
    Login -->|admin login link| AdminLogin[AdminLoginActivity]
    Login -->|success| Home
    Register -->|success| Home
    AdminLogin -->|success| Dash

    Home --> Detail[ProductDetailActivity]
    Home --> Cart[CartActivity]
    Home --> Orders[OrderHistoryActivity]
    Home --> Profile[ProfileActivity]
    Detail --> Cart
    Cart --> Checkout[CheckoutActivity]
    Checkout -->|order placed dialog| Orders
    Checkout -->|continue shopping| Home

    Dash --> MP[ManageProductsActivity]
    Dash --> MO[ManageOrdersActivity]
    Dash --> MC[ManageCustomersActivity]
    Dash --> PD[PaymentDetailsActivity]
    MP --> AddP[AddProductActivity]
    MP --> EditP[EditProductActivity]
```

## Customer flow
Splash → Login/Register → Home → Product Detail → Cart → Checkout → Order Confirmation dialog → Order History / Home.

## Admin flow
Splash/Login → Admin Login → Dashboard → (Manage Products | Manage Orders | Manage Customers | Payment Details).
