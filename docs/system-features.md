# JPetStore 6 – System Features Guide

## 1. Overview
JPetStore 6 is an open-source Java web-based e-commerce system built on Spring, MyBatis 3, and an embedded HSQLDB in-memory database. It simulates an online pet store supporting catalog browsing, keyword search, session-based shopping cart management, user account registration, and multi-step order checkout.

## 2. User Roles & Access Levels

| Role, Access Scope, Key Capabilities |
**Guest / Visitor**
Browse categories, products, and items; search pets by keyword; add/update/remove items in the session shopping cart; register a new account.
**Registered Customer**
Authenticated session (e.g., default test account `j2ee` / `j2ee`) | All Guest capabilities, plus sign-in/sign-out, profile and banner preferences editing, checkout/order placement, and past order history viewing. 

## 3. Core Functional Modules
### A. Product Catalog & Search (`CatalogController` / `CatalogService`)
* **Hierarchical Browsing:** Organizes inventory into three levels: **Category** (Fish, Dogs, Reptiles, Cats, Birds) → **Product** (e.g., Bulldog, Koi) → **Item** (specific SKU, list price, attributes, and real-time stock quantity).
* **Keyword Search:** Queries product names and descriptions using case-insensitive wildcard matching (`%keyword%`) via `ProductMapper`.

### B. Session Shopping Cart (`Cart` / `CartController`)
* **Session-Scoped Persistence:** Stores selected `CartItem` objects in the user's HTTP session without requiring login prior to checkout.
* **Cart Operations:** Supports adding items by `itemId`, incrementing/modifying item quantities, removing individual items, and dynamically calculating line-item totals and cart subtotals.

### C. User Account & Preferences (`AccountController` / `AccountService`)
* **Authentication:** Validates credentials against the `SIGNON` table (`username` and `password`).
* **Registration & Profile Management:** Creates and updates records across three linked tables (`ACCOUNT`, `PROFILE`, and `SIGNON`), including contact/shipping details, language preference, favorite pet category, and optional MyList/banner display flags.

### D. Order Checkout & Inventory Deduction (`OrderController` / `OrderService`)
* **Checkout Workflow:** Requires an authenticated user and a non-empty cart; captures payment details (card type, number, expiry) and billing/shipping addresses (with optional separate shipping address form).
* **Transactional Order Processing:** Inserts the order header (`ORDERS`), order status (`ORDERSTATUS`), and individual line items (`LINEITEM`), increments sequence IDs (`SEQUENCE`), and atomically deducts purchased quantities from `INVENTORY`.
* **Order History:** Retrieves past orders and itemized receipts for the logged-in user.

---

## 4. Feature-to-Codebase Mapping

* **Catalog & Search**
  * **Controller (`web/controllers`):** `CatalogController.java`
  * **Service (`service`):** `CatalogService.java`
  * **Persistence (`mapper`):** `CategoryMapper`, `ProductMapper`, `ItemMapper`

* **Shopping Cart**
  * **Controller (`web/controllers`):** `CartController.java`
  * **Service (`service`):** None *(managed directly via the session-backed `Cart` domain object)*
  * **Persistence (`mapper`):** `ItemMapper` *(used for stock and item lookup)*

* **Account & Auth**
  * **Controller (`web/controllers`):** `AccountController.java`
  * **Service (`service`):** `AccountService.java`
  * **Persistence (`mapper`):** `AccountMapper`

* **Orders & Checkout**
  * **Controller (`web/controllers`):** `OrderController.java`
  * **Service (`service`):** `OrderService.java`
  * **Persistence (`mapper`):** `OrderMapper`, `LineItemMapper`, `SequenceMapper`, `ItemMapper`