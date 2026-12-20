# Sudsy

A multi-platform laundry reservation and real-time slot-locking system built with React, Spring Boot 3, PostgreSQL (Supabase), PayMongo, and Kotlin (Android).

> **Note on internal identifiers:** The user-facing product is branded **Sudsy** (originally developed as WashQ for IT342). Backend Java packages (`edu.cit.abel.washq`), Spring application metadata, database schemas, environment variable names, and REST API routes remain unchanged to preserve compatibility.

---

## Features

- **Real-Time 2-Hour Slot Locking:** Live capacity tracking per drop-off window with concurrency guards (`SLOT-001` capacity limit and `SLOT-002` duplicate-booking prevention).
- **3-Step Booking Configurator:** Split-pane desktop configurator (`Service → Slot & Weight → Review & Pay`) with a sticky Liquid Glass live receipt and instant total calculation.
- **Online Checkout & Webhooks:** PayMongo checkout integration supporting GCash, Card, and GrabPay, with webhook-driven payment confirmation and transactional email notifications.
- **Authentication & 3-Role RBAC:** Stateless JWT authentication (24h expiry, BCrypt password hashing) and Google OAuth sign-in across `CUSTOMER`, `STAFF`, and `ADMIN` roles.
- **Live Cycle Tracking:** 5-stage wash cycle tracker (`Pending → Confirmed → In Progress → Ready for Pickup → Completed`) with expandable order breakdowns and cancellation guards.
- **Staff & Admin Console:** Translucent inset sidebar, unified KPI strip, fast queue search/filters, one-click stage advancement (`Advance Stage`), and service catalog management (`/admin/services`).
- **Local Weather Telemetry:** Live Cebu City weather context surfaced in the customer overview header via OpenWeatherMap.
- **Multi-Platform Clients:** Responsive React web app (`web/`) and native Android client (`mobile/`).

---

## Design System

The web interface uses an **Apple Studio White + Liquid Glass** visual language defined in [DESIGN.md](./DESIGN.md) and documented in [docs/SUDSY_OVERHAUL.md](./docs/SUDSY_OVERHAUL.md):

- **Canvas & Surfaces:** Studio white (`#FFFFFF`) to cool alabaster (`#F6F9FC`) with restrained Liquid Glass floating chrome (`backdrop-filter: blur(20px) saturate(180%)`).
- **Palette:** Cerulean Sky Blue (`#1677F2`) for primary actions and active progress, Warm Sunlit Yellow (`#F5B82E`) for in-progress cycles, and Crisp Tangerine Orange (`#F97316`) for high-attention capacity and pickup cues.
- **Typography:** SF Pro / Switzer hierarchy with a WCAG-compliant 3-tier ink ramp (`#0D0D0F`, `#48484D`, `#6B6B72`) and `tabular-nums` on all prices, weights, time windows, and reference IDs.
- **Brand Kit:** Multi-scale SVG and `@2x` WebP/PNG Sudsy assets in `web/public/brand/`.
- **Monochrome Variant:** A pure black-and-white study branch is preserved on [`ui/monochrome`](https://github.com/zydric/sudsy/tree/ui/monochrome).

---

## Tech Stack

| Layer | Technologies |
| :--- | :--- |
| **Web Frontend** | React 19, Vite 7, Tailwind CSS 3, React Router 7, Axios, Vitest |
| **Backend API** | Spring Boot 3 (Java 21), Spring Security, Spring Data JPA, Jakarta Validation, JavaMail, Maven |
| **Database** | PostgreSQL (Supabase Session Pooler) |
| **Integrations** | PayMongo Checkout & Webhooks, Google OAuth, OpenWeatherMap, Gmail SMTP |
| **Mobile** | Android / Kotlin (`mobile/`) |

---

## Project Structure

```text
sudsy/
├── backend/                          # Spring Boot 3 REST API
│   └── src/main/java/edu/cit/abel/washq/
│       ├── feature/                  # Auth, bookings, slots, services, payments, staff, weather
│       ├── shared/                   # Security/JWT, email templates, exceptions, DataSeeder
│       └── WashqApplication.java
├── web/                              # React 19 + Vite 7 web client
│   ├── public/brand/                 # Sudsy multi-scale icons & favicons
│   └── src/
│       ├── features/                 # Auth, dashboard, booking, orders, services, staff, profile
│       └── shared/                   # API client, layouts, UI primitives
├── mobile/                           # Android client
├── docs/                             # Overhaul summary & project documentation
├── DESIGN.md                         # Sudsy design system specification
└── README.md
```

---

## Local Setup

### Prerequisites

- **Java 21+** (JDK)
- **Node.js 18+** & **npm 9+**
- **PostgreSQL** database (e.g., Supabase)

### 1. Clone the Repository

```bash
git clone git@github.com:zydric/sudsy.git
cd sudsy
```

### 2. Configure Backend Environment

Create `backend/.env` with your database credentials and JWT secret:

```properties
# Required — Supabase Session Pooler (port 5432) or local PostgreSQL
DB_URL=jdbc:postgresql://<your-supabase-host>:5432/postgres
DB_USERNAME=<your-db-username>
DB_PASSWORD=<your-db-password>

# Required — generate with: openssl rand -hex 32
JWT_SECRET=<your-64-char-hex-secret>

# Optional integrations
GOOGLE_CLIENT_ID=
PAYMONGO_SECRET_KEY=
PAYMONGO_WEBHOOK_SECRET=
OPENWEATHERMAP_API_KEY=
MAIL_USERNAME=
MAIL_PASSWORD=
```

### 3. Run the Backend API

```bash
cd backend
./mvnw spring-boot:run
```

The API runs on `http://localhost:8080`. On first startup, `DataSeeder` automatically creates default operational accounts if they do not already exist:

| Role | Email | Password |
| :--- | :--- | :--- |
| **Admin** | `admin@washq.com` | `password123` |
| **Staff** | `staff@washq.com` | `password123` |

*(You can register a new Customer account directly from `/register`.)*

### 4. Run the Web Client

```bash
cd web
npm install
npm run dev
```

Open `http://localhost:5173` in your browser.

---

## Common Commands

### Web (`web/`)
```bash
npm run dev        # Start Vite dev server on :5173
npm run build      # Production bundle
npm run preview    # Preview production build
npm run lint       # Run ESLint
npx vitest run     # Run unit tests
```

### Backend (`backend/`)
```bash
./mvnw spring-boot:run   # Start Spring Boot API on :8080
./mvnw test-compile      # Verify Java compilation
./mvnw test              # Run backend tests
```

---

## License

Developed as part of IT342 coursework and redesigned as Sudsy.
