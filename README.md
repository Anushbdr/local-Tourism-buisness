# Karnataka Trails

A local tourism portal for Karnataka, built with Spring Boot, Java 21, plain HTML, CSS and JavaScript.

## Start on Windows

1. Install JDK 21 and Maven 3.9+ and make sure both are on PATH.
2. Double-click `run.bat` from the project folder. The first build may need internet access for Maven dependencies.
3. Open [the portal](http://127.0.0.1:8080) if the browser does not open automatically. Keep the server window open. Press Ctrl+C there to stop. If 8080 is busy, run `.\run.bat -Port 8081`.
4. Use one of the demo accounts in section 7 or sign up as a tourist or owner.

The launcher uses a persistent H2 database under `backend/data` and binds the dev server to loopback. MySQL is optional for local demos. Serve the pages through Spring Boot so login, search, uploads and booking requests use the same origin. Opening index.html directly does not start the API.

## Try the main journey

- Search for Coorg, open Kaveri Estate Sanctuary and sign in as a tourist. Save the listing and choose a service, a future date and a guest count within its capacity.
- Submit a request. The estimated amount follows the existing booking contract of service price times guests. The directory displays each business's base price. Booking requests don't charge a card or reserve live inventory.
- Log out and sign in as the owner. Open Booking Requests to respond. After completion the tourist can leave one review in My Bookings.
- Owners can register businesses and edit or pause services under Services & Photos. Admins can inspect pending listings, moderate reviews, manage accounts and edit the directory.

The demo uses fictional listings and illustrative AI-generated scenes. See [artwork.md](artwork.md) for the prompts. DM Sans and Lora are served locally with their licenses in `assets`. Replace demo imagery, accounts and data before public use.

---

## 1. Problem Statement & Objectives

Tourists exploring Karnataka often rely on fragmented listings with unverified hosts and unmoderated reviews, while small local businesses (homestays, guides, transport operators, restaurants) lack an affordable unified management portal.

**Objectives:**
- Connect tourists with **admin-verified** local tourism businesses across Karnataka.
- Provide local business owners with tools to register listings, upload photographs, manage services, and handle booking requests.
- Give administrators full control over users, business verification, destinations, categories, bookings, and review moderation.
- Maintain clean layered architecture, strong security, and database normalization ready for multi-state expansion.

---

## 2. Key Features

### Tourist
- Registration and session-based login (BCrypt password hashing).
- Browse Karnataka destinations with attractions and best time to visit.
- Search and filter businesses by destination, district, category, and price range.
- Sort listings by **Highest Rated**, **Lowest Price**, or **Newest**.
- View business photo galleries, services, pricing, and verified reviews.
- Submit booking requests, view history, and cancel eligible bookings.
- Save businesses to Favorites and manage personal profile & password.
- Submit **5-star reviews** exclusively for **COMPLETED** bookings (duplicate reviews prevented).

### Business Owner
- Register and log in as `BUSINESS_OWNER`.
- Register, edit, and delete tourism businesses across 7 categories.
- Upload validated photographs (JPG/PNG/WEBP, max 5 MB, UUID filenames).
- Add and manage services with custom prices, duration, and capacity.
- Accept, reject, or mark confirmed bookings as completed.
- View real-time KPIs (businesses, approved count, pending requests, booking value).

### Administrator
- Real-time platform statistics dashboard.
- Manage users (activate / deactivate accounts).
- Approve or reject business registrations with reasons and owner notifications.
- Full CRUD management for **Destinations** and **Business Categories**.
- Monitor all bookings and moderate or delete reviews.

---

## 3. Technology Stack

| Layer | Technologies |
|-------|--------------|
| **Frontend** | HTML5, CSS3, Vanilla JavaScript (ES6+), Responsive Design |
| **Backend** | Java 21, Spring Boot 3.4, Spring Web, Spring Data JPA, Spring Security, Hibernate, Jakarta Validation, Maven |
| **Database** | MySQL 8 (`smart_tourism_portal`), H2 (development and tests) |
| **Security** | BCrypt Password Hashing, Session Auth (`HttpOnly`), CSRF (`XSRF-TOKEN`), RBAC, Ownership Verification |

---

## 4. System Architecture

```mermaid
flowchart TB
    subgraph Client["Presentation Layer (HTML5 / CSS3 / Vanilla JS)"]
        UI["Public Pages & Role Dashboards\n(Tourist · Owner · Admin)"]
    end

    subgraph Server["Application Layer (Java 21 · Spring Boot 3.4)"]
        SEC["Spring Security\n(Session Auth · CSRF · RBAC · BCrypt)"]
        CTRL["REST Controllers\n(/api/auth · /destinations · /businesses\n/services · /bookings · /reviews · /admin)"]
        SVC["Service Layer\n(Business Logic · Ownership Checks\nFileStorageService · NotificationService)"]
        REPO["Spring Data JPA Repositories"]
    end

    subgraph Data["Data Layer"]
        DB[("MySQL 8\nsmart_tourism_portal")]
        FS[("Local Upload Storage\n/uploads/businesses\n/uploads/destinations")]
    end

    UI -->|"REST JSON / FormData\n(Same-Origin Cookies + X-XSRF-TOKEN)"| SEC
    SEC --> CTRL
    CTRL --> SVC
    SVC --> REPO
    SVC --> FS
    REPO --> DB
```

---

## 5. Database Design (ER Diagram)

```mermaid
erDiagram
    USERS ||--o{ BUSINESSES : owns
    USERS ||--o{ BOOKINGS : requests
    USERS ||--o{ REVIEWS : writes
    USERS ||--o{ FAVORITES : saves
    USERS ||--o{ NOTIFICATIONS : receives

    DESTINATIONS ||--o{ BUSINESSES : hosts
    BUSINESS_CATEGORIES ||--o{ BUSINESSES : classifies

    BUSINESSES ||--o{ BUSINESS_IMAGES : displays
    BUSINESSES ||--o{ SERVICES : offers
    BUSINESSES ||--o{ BOOKINGS : receives
    BUSINESSES ||--o{ REVIEWS : has
    BUSINESSES ||--o{ FAVORITES : bookmarked_in

    SERVICES ||--o{ BOOKINGS : booked_as
    BOOKINGS ||--o| REVIEWS : reviewed_by
```

**Tables:** `users`, `destinations`, `business_categories`, `businesses`, `business_images`, `services`, `bookings`, `reviews`, `favorites`, `notifications`.

> `destinations` includes `state` (default `'Karnataka'`) and `country` (default `'India'`) columns so other Indian states can be added without schema changes.

---

## 6. Folder Structure

```text
smart-tourism-portal/
├── database/
│   ├── schema.sql              # MySQL 8 DDL schema
│   └── seed.sql                # Karnataka destinations & categories seed SQL
├── backend/
│   ├── pom.xml
│   └── src/
│       ├── main/java/com/smarttourism/
│       │   ├── config/         # AppProperties, WebConfig, DataInitializer
│       │   ├── security/       # SecurityConfig, CsrfCookieFilter, UserDetails
│       │   ├── enums/          # Role, ApprovalStatus, BookingStatus, etc.
│       │   ├── entity/         # 10 JPA entities
│       │   ├── repository/     # 10 Spring Data JPA repositories
│       │   ├── dto/            # Validated Request/Response records
│       │   ├── exception/      # Centralized GlobalExceptionHandler
│       │   ├── service/        # Business logic & ownership verification
│       │   └── controller/     # 10 REST controllers
│       ├── main/resources/
│       │   └── application.yml
│       └── test/
│           ├── java/com/smarttourism/WorkflowIntegrationTest.java
│           └── resources/application-test.yml
├── assets/                      # Local illustrations and fonts
├── tokens.css, base.css, components.css, home.css, dashboard.css
├── api.js, ui.js, auth.js, directory.js, home.js
├── index.html                  # Homepage
├── login.html
├── register.html
├── destinations.html
├── destination-detail.html
├── businesses.html
├── business-detail.html
├── tourist-dashboard.html
├── owner-dashboard.html
├── admin-dashboard.html
├── bookings.html
├── favorites.html
├── profile.html
├── uploads/
│   ├── businesses/
│   └── destinations/
├── .env.example
├── .gitignore
└── README.md
```

---

## 7. Optional MySQL setup and demo accounts

### Prerequisites
- **Java 21** (Temurin / OpenJDK 21)
- **Apache Maven 3.9+**
- **MySQL 8.0+** (running locally)

### Step 1. Create a fresh MySQL database

**Only use schema.sql on a disposable database. It drops existing portal tables.** Back up any existing database and skip this step when reusing a configured database.
```bash
mysql -u root -p < database/schema.sql
mysql -u root -p smart_tourism_portal < database/seed.sql
```
MySQL demo seeding defaults to off. For an isolated MySQL demo set SEED_DEMO_DATA=true before startup. This creates the example users including an administrator. For a real deployment, provision an administrator privately and use a separate database with no demo accounts. Disabling seeding leaves existing accounts in place.

### Step 2: Configure Database Credentials
Never hardcode database credentials in source files. Set environment variables in PowerShell before starting the backend:
```powershell
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "your_mysql_password"
```

### Step 3: Build & Run Backend
```powershell
cd backend
mvn spring-boot:run
```
The backend starts on **http://127.0.0.1:8080** and serves the frontend pages from the main project folder on the same origin (eliminating CORS cookie/CSRF issues).

### Step 4: Access the Portal
Open **http://127.0.0.1:8080** in your browser.

### Demo accounts for the local dev profile
| Role | Email | Password |
|------|-------|----------|
| **Admin** | `admin@smarttourism.in` | `Admin@123` |
| **Business Owner** | `owner@smarttourism.in` | `Owner@123` |
| **Business Owner** | `coastal@smarttourism.in` | `Owner@123` |
| **Tourist** | `tourist@smarttourism.in` | `Tourist@123` |

---

## 8. REST API Reference

| Group | Method & Endpoint | Access |
|-------|-------------------|--------|
| **Auth** | `GET /api/auth/csrf`, `POST /api/auth/register`, `POST /api/auth/login`, `POST /api/auth/logout`, `GET /api/auth/me` | Public / Session |
| **Users** | `GET /api/users/me`, `PUT /api/users/me`, `PUT /api/users/me/password`, `GET /api/users/me/stats` | Authenticated |
| **Destinations** | `GET /api/destinations`, `GET /api/destinations/featured`, `GET /api/destinations/{id}`, `GET /api/destinations/districts`, `POST/PUT/DELETE /api/destinations` | Public GET · Admin Write |
| **Businesses** | `GET /api/businesses`, `GET /api/businesses/categories`, `GET /api/businesses/{id}`, `GET /api/businesses/my`, `GET /api/businesses/owner/stats`, `POST/PUT/DELETE /api/businesses`, `POST/DELETE /api/businesses/{id}/images` | Public Approved GET · Owner/Admin Write |
| **Services** | `GET /api/services/business/{businessId}`, `POST /api/services/business/{businessId}`, `PUT/DELETE /api/services/{serviceId}` | Public GET · Owner/Admin Write |
| **Bookings** | `POST /api/bookings`, `GET /api/bookings/my`, `GET /api/bookings/owner`, `PATCH /api/bookings/{id}/cancel`, `PATCH /api/bookings/{id}/status` | Role-scoped |
| **Reviews** | `GET /api/reviews/business/{businessId}`, `GET /api/reviews/my`, `POST /api/reviews` | Public GET · Tourist Completed Booking POST |
| **Favorites** | `GET /api/favorites`, `POST /api/favorites/{businessId}`, `DELETE /api/favorites/{businessId}` | Tourist |
| **Notifications** | `GET /api/notifications`, `GET /api/notifications/unread-count`, `PATCH /api/notifications/{id}/read`, `PATCH /api/notifications/read-all` | Authenticated |
| **Admin** | `GET /api/admin/stats`, `GET /api/admin/users`, `PATCH /api/admin/users/{id}/status`, `GET /api/admin/businesses`, `PATCH /api/admin/businesses/{id}/approval`, `GET/POST/PUT/DELETE /api/admin/categories`, `GET /api/admin/bookings`, `GET/PATCH/DELETE /api/admin/reviews` | Admin Only |

---

## 9. Running Automated Tests

```powershell
cd backend
mvn test
```
Covers registration, login, unauthorized/RBAC access prevention, owner isolation, business approval gating, service creation, favorites, booking lifecycle (PENDING → CONFIRMED → COMPLETED), duplicate review prevention, average rating recalculation, public filters, dashboard reads, deactivation of live sessions, service availability and cancellations.
