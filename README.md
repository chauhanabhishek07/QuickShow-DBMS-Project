# QuickShow — Online Movie Ticket Booking & Theatre Management System

[![Java](https://img.shields.io/badge/Java-25-ED8B00?logo=openjdk&logoColor=white)](https://openjdk.org/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.1.0-6DB33F?logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![React](https://img.shields.io/badge/React-19-61DAFB?logo=react&logoColor=black)](https://react.dev/)
[![MySQL](https://img.shields.io/badge/MySQL-8.4-4479A1?logo=mysql&logoColor=white)](https://www.mysql.com/)
[![Redis](https://img.shields.io/badge/Redis%20%2B%20Redisson-4.8.0-DC382D?logo=redis&logoColor=white)](https://redisson.org/)
[![Docker](https://img.shields.io/badge/Docker-Compose-2496ED?logo=docker&logoColor=white)](https://docs.docker.com/compose/)

**QuickShow** is a full-stack, concurrency-safe movie ticket booking and theatre management platform built as a Database Management Systems (DBMS) project for **Galaxy Cinemas**. It pairs a normalized MySQL relational schema and explicit `JdbcTemplate` raw SQL repositories with **Redisson distributed seat locking**, a two-phase booking/payment state machine, and a one-command Docker Compose setup.


![QuickShow Home](docs/screenshots/01-home.png)

---

## Table of Contents

- [Key Features](#key-features)
- [System Architecture](#system-architecture)
- [Concurrency & Booking Lifecycle](#concurrency--booking-lifecycle)
- [Database Design & Schema](#database-design--schema)
- [Quick Start with Docker](#quick-start-with-docker)
- [Demo Credentials](#demo-credentials)
- [API Overview](#api-overview)
- [Screenshots](#screenshots)
- [Project Structure](#project-structure)
- [Useful Docker Commands](#useful-docker-commands)

---

## Key Features

### Customer Experience
- **Movie Discovery & Filtering:** Browse active movies with search by title and filters for language, genre, and certification (`U`, `UA_7_PLUS`, `UA_13_PLUS`, `UA_16_PLUS`, `A`).
- **Theatre & Showtime Browsing:** Explore theatres by city, inspect screen types (`TWO_D`, `THREE_D`, `IMAX`, `IMAX_3D`, `FOUR_DX`), and view 10 days of scheduled shows.
- **Interactive Seat Layout:** Real-time show-specific seat map backed by `ShowSeatAllocates` (`AVAILABLE`, `RESERVED`, `BOOKED`).
- **Safe Checkout & Cancellation:** Authenticated checkout with `UPI`, `CREDIT_CARD`, or `DEBIT_CARD`, booking confirmation, booking history, and atomic ticket cancellation that restores seat availability.
- **Secure Authentication:** Stateless JWT authentication with BCrypt password hashing and role-based access (`CUSTOMER` / `ADMIN`).

### Admin Panel
- **Analytics Dashboard:** Revenue statistics, booking trends, top-performing movies, and theatre performance metrics.
- **Full Resource Management:** CRUD management for movies, movie cast, theatres, screens, and shows (with automatic `ShowSeatAllocates` initialization).
- **Operational Visibility:** Searchable views of all customer bookings and payment transactions.

---

## System Architecture

```text
Browser (http://localhost:3000)
        │
        ▼
┌──────────────────────────────┐
│  Frontend (Nginx + React 19) │  Serves Vite 8 SPA & proxies /api/*
└──────────────┬───────────────┘
               │  http://backend:8080/api/*
               ▼
┌──────────────────────────────┐
│   Backend (Spring Boot 4.1)  │  JWT Auth • Services • JdbcTemplate (Raw SQL)
└───────┬──────────────┬───────┘
        │              │
        ▼              ▼
┌──────────────┐ ┌──────────────┐
│  MySQL 8.4   │ │   Redis 7    │
│  (12 Tables) │ │  (Redisson)  │
└──────────────┘ └──────────────┘
```

- **Data Access Strategy:** All repository queries are written in explicit raw SQL using `JdbcTemplate` (no JPQL or Spring Data CRUD repositories), while JPA entities are retained with `spring.jpa.hibernate.ddl-auto=validate` to verify schema integrity on startup.
- **Same-Origin API Routing:** Nginx serves the React bundle on port `3000` and reverse-proxies `/api/` directly to the Spring Boot container.

---

## Concurrency & Booking Lifecycle

To prevent double-booking under concurrent traffic without holding distributed locks across payment I/O, checkout is split into two distinct database transactions plus a background recovery scheduler:

```text
1. Acquire Sorted Redisson Locks  ──►  lock:show:{showId}:seat:{seatId} (5s wait, watchdog lease)
2. Transaction 1 (Reserve)        ──►  Create PENDING Booking • Seats AVAILABLE → RESERVED • Recalculate Show.AvailableSeats
3. Release Redisson Locks         ──►  Reverse acquisition order (before payment call)
4. Process Payment                ──►  MockPaymentGateway (returns MOCK-<UUID> & PaymentStatus)
5. Transaction 2 (Finalize)       ──►  SUCCESS: PENDING → CONFIRMED, Seats RESERVED → BOOKED, Record Payment
                                       FAILED:  PENDING → FAILED,    Seats RESERVED → AVAILABLE, Record Payment
6. Background Expiry (60s loop)   ──►  PENDING bookings older than 10 min → EXPIRED, Seats RESERVED → AVAILABLE
```

- **Deadlock Prevention (`BookingSeatLockService`):** Requested seat IDs are deduplicated and sorted in ascending order before acquiring Redisson `RLock` instances, guaranteeing a global lock ordering across concurrent requests.
- **Authoritative Seat Counts (`BookingRepository`):** `Show.AvailableSeats` is never manually incremented or decremented; it is always recalculated directly from `ShowSeatAllocates` where `Status = 'AVAILABLE'`.
- **Single-Show Booking Enforcement:** `Booking` intentionally omits `ShowID` per the normalized schema; consistency ensuring all rows in `BookedSeats` for a booking belong to one show is enforced at the service layer.
- **Abandoned Reservation Cleanup (`ReservationExpiryScheduler`):** Runs every 60 seconds (`fixedDelay = 60_000`) to expire `PENDING` bookings older than 10 minutes and release their reserved seats.

---

## Database Design & Schema

The MySQL 8.4 database (`quickshow`) is normalized into **12 tables** and automatically initialized on first container boot via `SCHEMA/01_schema.sql` and `SCHEMA/02_seed.sql`:

| Table | Purpose |
| :--- | :--- |
| `Admin` | Administrator accounts and roles |
| `Customer` & `CustomerEmails` | Customer profiles (composite Name/Address, derived Age) and multivalued emails |
| `Movie` & `MovieCast` | Movie catalog and multivalued cast members |
| `Theatre` & `Screen` | Cinema locations (composite Address) and auditoriums (`TWO_D`, `THREE_D`, `IMAX`, `IMAX_3D`, `FOUR_DX`) |
| `Seat` | Weak entity identified by `(ScreenID, SeatID)` with unique `(ScreenID, RowNo, SeatNo)` |
| `Show` | Scheduled movie screenings with ticket price, status, and derived `AvailableSeats` |
| `ShowSeatAllocates` | Per-show seat state (`AVAILABLE`, `RESERVED`, `BOOKED`) and `ReservedByBookingID` FK |
| `Booking` & `BookedSeats` | Customer bookings (`PENDING`, `CONFIRMED`, `FAILED`, `CANCELLED`, `EXPIRED`) and booked seat mappings |
| `Payment` | Payment records (`UPI`, `CREDIT_CARD`, `DEBIT_CARD`) with unique `TransactionID` |


![Entity-Relationship Diagram](docs/diagrams/er-diagram.png)

---

## Quick Start with Docker

### Prerequisites
- [Docker Desktop](https://www.docker.com/products/docker-desktop/) (with Docker Compose v2)

### 1. Clone the Repository
```bash
git clone https://github.com/chauhanabhishek07/QuickShow-DBMS-Project.git
cd QuickShow-DBMS-Project
```

### 2. Start the Entire Stack
No manual `.env` file is required—`docker-compose.yml` provides working defaults (you can optionally copy `.env.example` to `.env` to customize credentials or ports):

```bash
docker compose up --build
```

Docker will automatically:
1. Start **MySQL 8.4** (host port `3307`), create the `quickshow` schema, and seed 20 movies (with dynamic release dates relative to `CURDATE()`), 12 theatres, 31 screens, 10 days of shows, demo accounts, and sample bookings.
2. Start **Redis 7** (host port `6380`) for Redisson distributed locks.
3. Build and start the **Spring Boot** backend on `http://localhost:8080`.
4. Build and start the **React + Nginx** frontend on `http://localhost:3000`.

### 3. Open the App
Visit **[http://localhost:3000](http://localhost:3000)** in your browser.

---

## Demo Credentials

All seeded accounts use the password **`password`** (stored as BCrypt hashes):

| Role | Email | Password |
| :--- | :--- | :--- |
| **Admin** | `admin@quickshow.com` | `password` |
| **Customer 1** | `aarav@quickshow.com` | `password` |
| **Customer 2** | `priya@quickshow.com` | `password` |
| **Customer 3** | `rohan@quickshow.com` | `password` |

> **Note:** Payments are handled by `MockPaymentGateway`, which simulates an instant `SUCCESS` response with a generated `MOCK-<UUID>` transaction ID.

---

## API Overview

| Domain | Endpoints | Access |
| :--- | :--- | :--- |
| **Auth** | `POST /api/auth/login`, `POST /api/auth/register`, `POST /api/admin/login` | Public |
| **Movies & Theatres** | `GET /api/movies`, `GET /api/movies/search`, `GET /api/movies/{id}`, `GET /api/theatres`, `GET /api/theatres/search` | Public |
| **Shows & Seats** | `GET /api/shows/movie/{id}/search`, `GET /api/theatres/{id}/shows/search`, `GET /api/shows/{id}/seats` | Public |
| **Customer & Bookings** | `GET /api/auth/me`, `GET /api/customer/profile`, `POST /api/bookings/checkout`, `GET /api/bookings`, `PUT /api/bookings/{id}/cancel` | `CUSTOMER` |
| **Admin Management** | CRUD under `/api/admin/movies`, `/api/admin/theatres`, `/api/admin/screens`, `/api/admin/shows`, `/api/admin/bookings`, `/api/admin/payments` | `ADMIN` |
| **Admin Analytics** | `GET /api/admin/statistics/{summary,revenue,bookings,movies/top,theatres}` | `ADMIN` |

---

## Screenshots

### Customer Experience
| Movie Discovery & Filters | Movie Details & Showtimes |
| :---: | :---: |
| ![Movies Filter](docs/screenshots/02-movies-filter.png) | ![Movie Detail](docs/screenshots/03-movie-detail-shows.png) |

### Seat Selection, Checkout & Bookings
| Interactive Seat Map | Checkout & Ticket Confirmation |
| :---: | :---: |
| ![Seat Layout](docs/screenshots/04-seat-layout.png) | ![Checkout Confirmation](docs/screenshots/05-checkout-confirmation.png) |

| My Bookings & Cancellation |
| :---: |
| ![My Bookings](docs/screenshots/06-my-bookings.png) |

### Admin Dashboard
| Revenue & Performance Analytics | Resource Management |
| :---: | :---: |
| ![Admin Dashboard](docs/screenshots/07-admin-dashboard.png) | ![Admin Management](docs/screenshots/08-admin-management.png) |

---

## Project Structure

```text
QuickShow-DBMS-Project/
├── docs/
│   ├── diagrams/              # ER diagram PNG
│   └── screenshots/           # UI screenshots for README
├── frontend/                  # React 19 + Vite 8 SPA + Nginx config & Dockerfile
├── project/                   # Spring Boot 4.1 backend (Java 25) & Dockerfile
├── SCHEMA/
│   ├── 01_schema.sql          # Ordered DDL for all 12 tables
│   └── 02_seed.sql            # Dynamic date-relative seed dataset
├── docker-compose.yml         # 4-service orchestration (mysql, redis, backend, frontend)
├── .env.example               # Optional environment overrides
└── README.md
```

---

## Useful Docker Commands

| Task | Command |
| :--- | :--- |
| **Start stack (keep existing DB data)** | `docker compose up` |
| **Rebuild backend after Java edits** | `docker compose up -d --build --no-deps backend` |
| **Rebuild frontend after React edits** | `docker compose up -d --build --no-deps frontend` |
| **Stop containers (keep DB data)** | `docker compose down` |
| **Full reset (wipe DB & re-run `SCHEMA/` SQL)** | `docker compose down -v && docker compose up --build` |