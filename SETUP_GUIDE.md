# ShopEasy — Android E-Commerce App
## Complete Step-by-Step Setup Guide

---

## PROJECT STRUCTURE OVERVIEW

```
app/
├── src/main/
│   ├── AndroidManifest.xml
│   ├── java/com/example/ecommerceapp/
│   │   ├── data/
│   │   │   ├── model/Models.kt
│   │   │   └── repository/FirebaseRepository.kt
│   │   └── ui/
│   │       ├── adapter/
│   │       │   ├── CartAdapter.kt
│   │       │   ├── CategoryAdapter.kt
│   │       │   ├── OrderAdapter.kt
│   │       │   ├── ProductAdapter.kt
│   │       │   ├── SellerProductAdapter.kt
│   │       │   └── WishlistAdapter.kt
│   │       ├── auth/
│   │       │   ├── AuthActivity.kt
│   │       │   ├── AuthViewModel.kt
│   │       │   ├── LoginFragment.kt
│   │       │   ├── RegisterFragment.kt
│   │       │   └── SplashActivity.kt
│   │       ├── buyer/
│   │       │   ├── BuyerMainActivity.kt
│   │       │   ├── BuyerProfileFragment.kt
│   │       │   ├── BuyerViewModel.kt
│   │       │   ├── CartFragment.kt
│   │       │   ├── CheckoutFragment.kt
│   │       │   ├── HomeFragment.kt
│   │       │   ├── OrdersFragment.kt
│   │       │   ├── ProductDetailFragment.kt
│   │       │   └── WishlistFragment.kt
│   │       └── seller/
│   │           ├── AddEditProductFragment.kt
│   │           ├── SellerDashboardFragment.kt
│   │           ├── SellerMainActivity.kt
│   │           ├── SellerOrdersFragment.kt
│   │           ├── SellerProfileFragment.kt
│   │           └── SellerViewModel.kt
│   └── res/
│       ├── color/
│       │   └── selector_category_text.xml
│       ├── drawable/  (all icons + backgrounds)
│       ├── layout/    (all activity + fragment + item layouts)
│       ├── menu/
│       │   ├── menu_buyer_bottom_nav.xml
│       │   └── menu_seller_bottom_nav.xml
│       ├── navigation/
│       │   ├── nav_auth.xml
│       │   ├── nav_buyer.xml
│       │   └── nav_seller.xml
│       └── values/
│           ├── colors.xml
│           ├── strings.xml
│           └── themes.xml
```

---

## STEP 1 — Create New Android Studio Project

1. Open **Android Studio** (Electric Eel or newer recommended).
2. Click **New Project**.
3. Select **Empty Views Activity**.
4. Configure:
   - **Name**: `ECommerceApp`
   - **Package name**: `com.example.ecommerceapp`
   - **Save location**: any folder you choose
   - **Language**: `Kotlin`
   - **Minimum SDK**: `API 24 (Android 7.0)`
5. Click **Finish** and wait for Gradle to sync.

---

## STEP 2 — Set Up Firebase

### 2a. Create Firebase Project
1. Go to https://console.firebase.google.com
2. Click **Add project** → name it `ShopEasy` → Continue.
3. Disable Google Analytics (optional) → **Create project**.

### 2b. Register Android App in Firebase
1. In Firebase Console, click the **Android icon** (</> Android).
2. Enter package name: `com.example.ecommerceapp`
3. Enter app nickname: `ShopEasy`
4. Click **Register app**.
5. **Download `google-services.json`** — you will need this in Step 3.
6. Click **Next** through the remaining steps.

### 2c. Enable Firebase Authentication
1. In Firebase Console → **Authentication** → **Get started**.
2. Click **Email/Password** provider → toggle **Enable** → **Save**.

### 2d. Create Firestore Database
1. In Firebase Console → **Firestore Database** → **Create database**.
2. Choose **Start in test mode** (for development).
3. Select a Cloud Firestore location nearest to you → **Enable**.

### 2e. Enable Firebase Storage
1. In Firebase Console → **Storage** → **Get started**.
2. Choose **Start in test mode** → **Next** → **Done**.

### 2f. Set Firestore Security Rules (for development)
Go to **Firestore → Rules** tab and paste:

```
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /{document=**} {
      allow read, write: if request.auth != null;
    }
  }
}
```
Click **Publish**.

---

## STEP 3 — Place Files in Android Studio

### 3a. Place google-services.json
- Copy `google-services.json` (downloaded in Step 2b).
- In Android Studio, switch view to **Project** (not Android) in the left panel.
- Navigate to `app/` folder.
- Paste `google-services.json` directly inside the `app/` folder.
  (Path should be: `YourProject/app/google-services.json`)

### 3b. Replace build.gradle files
Two Gradle files need replacing:

**Project-level** `build.gradle` (root of project, NOT inside `app/`):
- Replace entire content with the provided `build.gradle` (project-level).

**App-level** `build.gradle` (inside `app/` folder):
- Replace entire content with the provided `app/build.gradle`.

**`settings.gradle`** (root of project):
- Replace entire content with the provided `settings.gradle`.

After replacing, click **Sync Now** in the yellow bar at the top.

---

## STEP 4 — Create the Package Structure

In Android Studio (left panel, **Android** view):

1. Right-click `app/src/main/java/com/example/ecommerceapp`
2. Create the following sub-packages one by one:
   - `data.model`
   - `data.repository`
   - `ui.adapter`
   - `ui.auth`
   - `ui.buyer`
   - `ui.seller`

To create a package: Right-click → **New** → **Package** → type the name.

---

## STEP 5 — Create Kotlin Source Files

For each `.kt` file, right-click the correct package → **New** → **Kotlin Class/File** → select **File** → paste the full code.

### In `data/model/`:
- `Models.kt`

### In `data/repository/`:
- `FirebaseRepository.kt`

### In `ui/auth/`:
- `AuthViewModel.kt`
- `SplashActivity.kt`
- `AuthActivity.kt`
- `LoginFragment.kt`
- `RegisterFragment.kt`

### In `ui/buyer/`:
- `BuyerViewModel.kt`
- `BuyerMainActivity.kt`
- `HomeFragment.kt`
- `ProductDetailFragment.kt`
- `CartFragment.kt`
- `CheckoutFragment.kt`
- `WishlistFragment.kt`
- `BuyerProfileFragment.kt`
- `OrdersFragment.kt`

### In `ui/seller/`:
- `SellerViewModel.kt`
- `SellerMainActivity.kt`
- `SellerDashboardFragment.kt`
- `AddEditProductFragment.kt`
- `SellerOrdersFragment.kt`
- `SellerProfileFragment.kt`

### In `ui/adapter/`:
- `ProductAdapter.kt`
- `CartAdapter.kt`
- `WishlistAdapter.kt`
- `OrderAdapter.kt`
- `CategoryAdapter.kt`
- `SellerProductAdapter.kt`

---

## STEP 6 — Set Up Resource Files

### 6a. AndroidManifest.xml
Replace the **entire content** of `app/src/main/AndroidManifest.xml` with the provided `AndroidManifest.xml`.

### 6b. Layout files (`res/layout/`)
Create each XML file listed below. Right-click `res/layout/` → **New** → **Layout Resource File** → name it exactly → paste the content.

**Activity layouts:**
- `activity_splash.xml`
- `activity_auth.xml`
- `activity_buyer_main.xml`
- `activity_seller_main.xml`

**Fragment layouts:**
- `fragment_login.xml`
- `fragment_register.xml`
- `fragment_home.xml`
- `fragment_product_detail.xml`
- `fragment_cart.xml`
- `fragment_checkout.xml`
- `fragment_wishlist.xml`
- `fragment_buyer_profile.xml`
- `fragment_orders.xml`
- `fragment_seller_dashboard.xml`
- `fragment_add_edit_product.xml`
- `fragment_seller_orders.xml`
- `fragment_seller_profile.xml`

**RecyclerView item layouts:**
- `item_product.xml`
- `item_cart.xml`
- `item_wishlist.xml`
- `item_order.xml`
- `item_category.xml`
- `item_seller_product.xml`

### 6c. Navigation graphs (`res/navigation/`)
If the `navigation/` folder doesn't exist:
Right-click `res/` → **New** → **Android Resource Directory** → Resource type: `navigation`.

Create:
- `nav_auth.xml`
- `nav_buyer.xml`
- `nav_seller.xml`

### 6d. Menu files (`res/menu/`)
If the `menu/` folder doesn't exist:
Right-click `res/` → **New** → **Android Resource Directory** → Resource type: `menu`.

Create:
- `menu_buyer_bottom_nav.xml`
- `menu_seller_bottom_nav.xml`

### 6e. Values files (`res/values/`)
Replace or create:
- `colors.xml` — replace existing content with provided file.
- `strings.xml` — replace existing content with provided file.
- `themes.xml` — replace existing content with provided file.

Create `res/values-night/themes.xml` for dark mode:
Right-click `res/` → **New** → **Android Resource Directory** → Directory name: `values-night` → OK.
Then create `themes.xml` inside it.

### 6f. Drawable files (`res/drawable/`)
Create each XML drawable by right-clicking `res/drawable/` → **New** → **Drawable Resource File**:
- `ic_nav_home.xml`
- `ic_nav_cart.xml`
- `ic_nav_wishlist.xml`
- `ic_nav_profile.xml`
- `ic_nav_orders.xml`
- `ic_product_placeholder.xml`
- `bg_search.xml`
- `bg_category_chip.xml`
- `bg_card.xml`
- `bg_status_chip.xml`
- `bg_spinner.xml`
- `selector_category_chip.xml`

### 6g. Color selector (`res/color/`)
If the `color/` folder doesn't exist:
Right-click `res/` → **New** → **Android Resource Directory** → Resource type: `color`.

Create:
- `selector_category_text.xml`

---

## STEP 7 — Sync and Build

1. Click **Build** → **Clean Project**.
2. Click **Build** → **Rebuild Project**.
3. Fix any red underlines by:
   - Making sure all file names match exactly (case-sensitive).
   - Confirming package names at the top of every `.kt` file match `com.example.ecommerceapp`.
   - Re-running **Sync Project with Gradle Files** (elephant icon in toolbar).

---

## STEP 8 — Run the App

1. Connect a physical Android device (API 24+) **or** create an AVD:
   - **Tools** → **Device Manager** → **Create Device** → Pixel 6 → API 33 → Finish.
2. Click the green **Run** button (▶).
3. The app will launch showing the Splash screen.
4. If no user is logged in it navigates to Login automatically.

---

## STEP 9 — Test the App

### Register as a Buyer
1. Tap **Register** → fill Name, Email, Password → select **Buyer** → Create Account.
2. You'll land on the **Home** screen with bottom navigation: Home, Cart, Wishlist, Profile.
3. Browse products (initially empty until a seller adds some).

### Register as a Seller
1. Log out from Profile → Register again with a different email → select **Seller**.
2. You'll land on the **Seller Dashboard** with: Products, Orders, Profile tabs.
3. Tap **+** (FAB) → fill product details → Save.
4. The product now appears in the buyer's Home screen.

### Test Full Buyer Flow
1. Log in as Buyer → Browse products → tap a product for detail view.
2. Tap **Add to Cart** → go to Cart tab → adjust quantities → tap **Checkout**.
3. Fill delivery address + phone → **Place Order**.
4. Go to **Profile** → **My Orders** to see the order with status "Placed".

### Test Seller Order Management
1. Log in as Seller → **Orders** tab → find the buyer's order.
2. Use the status **Spinner** → select "Confirmed" / "Shipped" / "Delivered" → **Update**.
3. Log in as Buyer → My Orders → status should reflect the change.

---

## STEP 10 — Common Issues & Fixes

| Issue | Fix |
|---|---|
| `google-services.json` not found | Place it in `app/` folder (same level as `app/build.gradle`) |
| `FirebaseApp is not initialized` | Confirm `google-services.json` package name matches `applicationId` in `app/build.gradle` |
| Navigation graph not found | Confirm `navigation/` folder exists under `res/` and all three nav XML files are there |
| `ViewBinding` not found | Confirm `buildFeatures { viewBinding true }` is in `app/build.gradle` |
| Bottom nav items not navigating | Confirm menu item `android:id` values exactly match fragment IDs in the nav graph |
| Glide not loading images | Add product image URLs that are publicly accessible HTTPS links (e.g. Unsplash URLs) |
| Firestore permission denied | Check Firestore rules — make sure test mode rules are published |
| Build error: unresolved reference | Run **File → Invalidate Caches / Restart** in Android Studio |

---

## STEP 11 — Adding Sample Products (Seed Data)

Since the app starts with no products, add sample data one of two ways:

**Option A — Through the Seller UI:**
1. Register/login as Seller.
2. Tap **+** and add products with image URLs from https://picsum.photos (e.g. `https://picsum.photos/seed/phone/400/400`).

**Option B — Directly in Firestore Console:**
1. Go to Firebase Console → Firestore.
2. Create a collection named `products`.
3. Add a document with fields:
   ```
   id: (auto-generated)
   sellerId: "test_seller_uid"
   sellerName: "Test Seller"
   name: "Wireless Headphones"
   description: "High quality sound"
   price: 1999.0
   category: "Electronics"
   imageUrl: "https://picsum.photos/seed/headphones/400/400"
   stock: 50
   rating: 4.5
   reviewCount: 120
   createdAt: (current timestamp as number)
   ```

---

## APP FEATURE SUMMARY

| Feature | Buyer | Seller |
|---|---|---|
| Register / Login | ✅ | ✅ (separate role) |
| Browse products | ✅ | — |
| Search products | ✅ | — |
| Filter by category | ✅ | — |
| Product detail view | ✅ | — |
| Add to cart | ✅ | — |
| Adjust cart quantities | ✅ | — |
| Wishlist | ✅ | — |
| Checkout & place order | ✅ | — |
| View my orders + tracking | ✅ | — |
| Profile edit | ✅ | ✅ |
| List products | — | ✅ |
| Edit / Delete products | — | ✅ |
| View incoming orders | — | ✅ |
| Update order status | — | ✅ |
