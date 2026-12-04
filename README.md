# CAMPUS RIDE — Smart Campus Transportation & Live Location

A full-stack rebuild of **CAMPUS RIDE** preserving the original glassmorphism visual identity, mobile-first responsive shell, and multi-portal workflows using **HTML5, CSS3, Vanilla JavaScript, Java 17 Spring Boot, Spring Security (JWT + BCrypt), Spring WebSocket (STOMP), and MySQL**.

---

## Project Structure

```text
pblproject/
├── frontend/
│   ├── index.html                  # Splash, Unified Login, Role-Based Registration, Forgot Password
│   ├── student-dashboard.html      # Student Portal, Quick Actions, Live Map & Route Timeline
│   ├── driver-dashboard.html       # Driver Console, GPS Sharing, QR Scanner, Roster & Alerts
│   ├── admin-dashboard.html        # Admin Command Center (Overview, Students, Drivers, Fleet, Reports, Routes, Alerts)
│   ├── profile.html                # Role-Aware Profile (Student / Driver / Admin) & Edit Profile Modal
│   ├── css/
│   │   └── styles.css              # Original Glassmorphism Theme & Responsive Media Queries
│   ├── js/
│   │   ├── config.js               # API base detection & JWT session storage
│   │   ├── api.js                  # Fetch API wrapper, protected file download, QR URL helper
│   │   ├── ui.js                   # Toast alerts, modals, loading states, HTML escaping
│   │   ├── websocket.js            # STOMP over SockJS real-time client
│   │   ├── auth.js                 # Login, Registration, Forgot Password, Google Sign-In config check
│   │   ├── student.js              # Student Dashboard, Attendance, Live Map (Google Maps / Leaflet), SOS
│   │   ├── driver.js               # Driver Trip Controls, Real Device GPS / Demo GPS Mode, QR Verification
│   │   ├── admin.js                # Admin CRUD, Broadcasts, SOS Management, PDF & CSV Exports
│   │   └── profile.js              # Role-Aware Profile & Edit Account Profile
│   └── assets/
│       └── campus-logo.svg         # Brand vector icon
├── backend/
│   ├── pom.xml                     # Maven configuration (Spring Boot 3.3.5, MySQL, JWT, ZXing, OpenPDF)
│   └── src/main/
│       ├── java/com/campusride/
│       │   ├── CampusRideApplication.java
│       │   ├── config/             # WebSocketConfig, WebMvcConfig, SampleDataSeeder
│       │   ├── controller/         # Auth, Student, Driver, Admin, BusPass, Profile, Sos, GlobalExceptionHandler
│       │   ├── dto/                # AuthDtos, DashboardDtos, ActionDtos
│       │   ├── model/              # JPA Entities for all 11 MySQL tables
│       │   ├── repository/         # Spring Data JPA Repositories
│       │   ├── security/           # JwtUtil, JwtAuthenticationFilter, CampusUserDetailsService, SecurityConfig
│       │   └── service/            # Auth, Student, Driver, Admin, BusPass, NotificationSos, ReportExport
│       └── resources/
│           └── application.properties
├── database/
│   ├── schema.sql                  # MySQL DDL for 11 relational tables + foreign keys + indexes
│   └── sample-data.sql             # Clearly separated sample demonstration dataset
└── README.md
```

---

## Database Setup (MySQL)

1. Install **MySQL 8.0+** and ensure the MySQL service is running on port `3306`.
2. Create the schema:
   ```bash
   mysql -u root -p < database/schema.sql
   ```
3. *(Optional)* Load sample demonstration records manually, **or** leave `campusride.seed.enabled=true` in `application.properties` so `SampleDataSeeder` inserts sample records automatically when tables are empty:
   ```bash
   mysql -u root -p < database/sample-data.sql
   ```

### Tables Included (11)
`routes`, `bus_stops`, `buses`, `drivers`, `students`, `administrators`, `bus_passes`, `trips`, `attendance`, `notifications`, `sos_alerts`.

---

## Backend Setup (Java 17 + Spring Boot)

### Prerequisites
- **Java JDK 17+**
- **Maven 3.9+**
- **MySQL 8.0+**

### Environment Variables (Recommended)
Configure database credentials and optional API keys via environment variables instead of editing source files:

| Variable | Description | Default (Local Dev) |
|---|---|---|
| `DB_URL` | MySQL JDBC URL | `jdbc:mysql://localhost:3306/campus_ride?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Kolkata` |
| `DB_USERNAME` | MySQL username | `root` |
| `DB_PASSWORD` | MySQL password | *(empty)* |
| `JWT_SECRET` | HMAC-SHA256 JWT signing secret (>= 32 chars) | Dev placeholder in `application.properties` |
| `CAMPUSRIDE_ADMIN_REG_KEY` | Authorization key required when registering a new Admin | `CAMPUS-ADMIN-2026` |
| `CAMPUSRIDE_SEED_ENABLED` | Seed sample demo data if DB is empty (`true`/`false`) | `true` |
| `GOOGLE_MAPS_API_KEY` | *(Optional)* Google Maps JS API key; falls back to Leaflet + OpenStreetMap if unset | *(disabled)* |
| `GOOGLE_OAUTH_CLIENT_ID` | *(Optional)* Google Sign-In OAuth Client ID; hidden if unset | *(disabled)* |

### Run the Backend
```bash
cd backend
mvn spring-boot:run
```
Spring Boot starts on **`http://localhost:8080`**.

---

## Running the Frontend

### Option A: Served Directly by Spring Boot (Recommended)
`WebMvcConfig` automatically serves `../frontend/` when running from `backend/`. Open:
- **`http://localhost:8080/`**

### Option B: Standalone Static Server
Serve `frontend/` on port `5500` (e.g., VS Code Live Server or Python):
```bash
cd frontend
python -m http.server 5500
```
Open **`http://localhost:5500/index.html`**. `frontend/js/config.js` automatically targets `http://localhost:8080` for REST and WebSocket calls.

---

## Sample Demonstration Accounts
When `SampleDataSeeder` seeds the database (`campusride.seed.enabled=true`), the following **sample/demo** accounts are available (passwords are stored as BCrypt hashes):

| Role | Email / ID | Password |
|---|---|---|
| **Student** | `shravani@campus.edu` (or `PRN20248901`) | `Student@123` |
| **Driver** | `driver@campus.edu` (or `DRV-4091`) | `Driver@123` |
| **Admin** | `admin@campus.edu` (or `ADM-001`) | `Admin@123` |

*For new Admin self-registration, use the configured `CAMPUSRIDE_ADMIN_REG_KEY` (`CAMPUS-ADMIN-2026` in local dev).*

---

## Cloud Deployment Guide (Render + Aiven Free MySQL + GitHub Pages)

GitHub Pages hosts only the static `frontend/`. To run the full Java Spring Boot + MySQL backend in the cloud for free:

### Step 1: Create a Free Cloud MySQL Database (Aiven)
1. Sign in at **[aiven.io](https://aiven.io/)** and create a **Free MySQL** service.
2. Once running, copy the **Host**, **Port**, **User** (`avnadmin`), **Password**, and **Database Name** (`defaultdb`).
3. Build your JDBC URL:
   ```text
   jdbc:mysql://<HOST>:<PORT>/defaultdb?sslMode=REQUIRED&serverTimezone=Asia/Kolkata
   ```
   *(Spring Boot has `JPA_DDL_AUTO=update` and `CAMPUSRIDE_SEED_ENABLED=true`, so it will create all 11 tables and seed sample demo accounts automatically on startup.)*

### Step 2: Deploy the Spring Boot Backend (Render)
1. Sign in at **[render.com](https://render.com/)** with your GitHub account.
2. Click **New + → Blueprint** (or **Web Service**) and select **`shravanilohote/PBL_project`**.
3. Render automatically reads [`render.yaml`](render.yaml) and [`backend/Dockerfile`](backend/Dockerfile).
4. Enter the three required MySQL environment variables when prompted:
   - `DB_URL` = your Aiven JDBC URL above
   - `DB_USERNAME` = `avnadmin`
   - `DB_PASSWORD` = your Aiven password
5. Wait for the build to finish (`healthCheckPath: /api/auth/config` turns green), then copy your live Render URL (e.g., `https://campus-ride-backend.onrender.com`).

### Step 3: Connect GitHub Pages Frontend to Your Cloud Backend
1. Open [`frontend/js/config.js`](frontend/js/config.js) and set:
   ```js
   const DEPLOYED_BACKEND_URL = 'https://your-render-service.onrender.com';
   ```
2. Commit and push to `main`. GitHub Actions will redeploy `https://shravanilohote.github.io/PBL_project/`, switching it from Static Demo Mode to your live cloud Spring Boot + MySQL backend.

---

## Key Features & Integrations

- **Authentication & RBAC:** BCrypt password hashing, JWT Bearer tokens, role-guarded endpoints (`STUDENT`, `DRIVER`, `ADMIN`), Remember Me, Forgot Password, and Google Sign-In gating when OAuth is unconfigured.
- **Honest GPS Tracking:** Driver Console requests real browser Geolocation (`navigator.geolocation.watchPosition`) after user permission (`DEVICE_GPS`). If permission is denied or unavailable, a clearly labelled **`DEMO GPS MODE`** (`DEMO_MODE`) is available without misrepresenting simulated data as live GPS.
- **Interactive Maps:** Uses **Google Maps JavaScript API** when `GOOGLE_MAPS_API_KEY` is configured, and falls back seamlessly to **Leaflet + OpenStreetMap** with route polylines, stop pins, user pin, and moving bus marker.
- **QR Digital Bus Pass:** Server-side PNG QR generation via **ZXing** (`/api/passes/qr`) and driver-side camera (`BarcodeDetector`) + manual pass verification (`/api/passes/verify`) that marks students `ONBOARD` in real time.
- **Real-Time WebSocket (STOMP):**
  - `/topic/bus-location` — Live bus coordinates, speed, ETA, and GPS source
  - `/topic/attendance` — Student `NOT_COMING` and `ONBOARD` status updates
  - `/topic/notifications` — Admin broadcasts & arrival alerts
  - `/topic/sos` — Immediate Emergency SOS alerts to Admin Command Center
- **PDF & CSV Exports:** Downloadable Weekly Ridership PDF Report (`/api/admin/reports/weekly/pdf` via **OpenPDF**) and System Roster CSV Export (`/api/admin/reports/roster/csv`).
