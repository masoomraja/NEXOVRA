# 🌌 NEXOVRA — AI-Powered Anomaly Detection & Operations Dashboard

NEXOVRA is an end-to-end telemetry monitoring, unsupervised anomaly detection, and real-time alerting platform. It integrates a **Java Spring Boot 3.x** backend, a **Python FastAPI** machine learning service running **scikit-learn's Isolation Forest**, and an interactive, glassmorphic **React Vite** dashboard styled with Vanilla CSS.

The platform continuously processes system telemetry (CPU, Memory, Disk usages, error rates, requests count, active users), detects outliers, classifies severity, tracks operational incidents, and routes real-time notifications to **Email** and **Slack Webhooks**.

---

## 📐 System Architecture

```
                      ┌───────────────────────┐
                      │       FRONTEND        │
                      │   NEXOVRA Dashboard   │
                      │  (React Vite on 5173) │
                      └───────────┬───────────┘
                                  │
                                  ▼ (JWT Bearer Token / CORS)
                      ┌───────────────────────┐
                      │    JAVA SPRING BOOT   │
                      │      MAIN BACKEND     │
                      │     (Port 8080)       │
                      └───────────┬───────────┘
                                  │
                 ┌────────────────┼────────────────┐
                 │                │                │
                 ▼                ▼                ▼
            ┌─────────┐      ┌──────────┐    ┌────────────┐
            │  H2/SQL │      │  ML API  │    │   Alert    │
            │Database │      │ (FastAPI)│    │   Engine   │
            │(Memory) │      │(Port 8000)│   │  (Backend) │
            └─────────┘      └────┬─────┘    └─────┬──────┘
                                  │                │
                                  ▼                ├── Email (SMTP)
                           Isolation Forest        │
                           Outlier scoring         └── Slack Webhook
```

---

## ⚡ Core Features

- **🤖 AI Outlier Detection:** Employs an unsupervised **Isolation Forest** model to flag multi-dimensional telemetry anomalies.
- **⚡ Live Ingestion Scheduler:** A background scheduler runs every 10 seconds to generate system telemetry, analyze them, and store results.
- **🔐 JWT Security & RBAC:** Complete request filter authentication protecting dashboards, setting overrides, and incident queues. Exposes Analyst, Admin, and Viewer access.
- **🚨 Real Slack & Email Integrations:** Fires real-time alerts containing telemetry parameters and anomaly scores to configured Slack channels via Webhooks and SMTP mailboxes.
- **📋 Incident Lifecycle Management:** Track anomalies in an active queue. Operators can **Acknowledge** and **Resolve** incidents dynamically.
- **🎨 Glassmorphic Dashboard UI:** Beautiful, dark-mode themed operator panel featuring dynamic Recharts utilization charts, stats widgets, and override simulation buttons.

---

## 📁 Repository Structure

```
NEXOVRA/
├── backend/                           # Java Spring Boot Main Backend
│   ├── src/main/java/com/nexovra/
│   │   ├── config/                    # Seeding config and beans
│   │   ├── controller/                # REST endpoints (Auth, Metrics, Incidents, Settings)
│   │   ├── security/                  # JWT filters, User Details and configurations
│   │   ├── scheduler/                 # Background metric generators
│   │   └── service/                   # Business logic (ML client, Alerting, Preprocessing)
│   └── pom.xml                        # Maven dependencies (Quartz, JWT, Mail, Security)
│
├── ml-service/                        # Python FastAPI Machine Learning Service
│   ├── main.py                        # FastAPI endpoints (/predict, /health)
│   ├── model.py                       # Isolation Forest training & prediction
│   ├── preprocessing.py               # Feature vector alignment
│   ├── schemas.py                     # Pydantic validation schemas
│   └── requirements.txt               # scikit-learn, fastapi, pandas, numpy
│
├── frontend/                          # React Dashboard Single Page App
│   ├── src/
│   │   ├── pages/                     # Dashboard, Logs, Incidents, Settings, Login
│   │   ├── services/                  # api.js HTTP client
│   │   ├── index.css                  # Premium Vanilla CSS stylesheet
│   │   └── App.jsx                    # Routing & global auth state
│   └── package.json                   # Vite, Recharts, Lucide-react
│
└── docker-compose.yml                 # Multi-container orchestration
```

---

## 🚀 Quick Start (Localhost Running)

Ensure you have **Java 21**, **Node.js**, and **Python 3.9+** installed.

### 1. Run Python ML Service
```bash
cd ml-service
pip install -r requirements.txt
uvicorn main:app --host 0.0.0.0 --port 8000
```
*The ML API will start on `http://localhost:8000`. It will automatically train a model on synthetic data if no pre-trained model exists.*

### 2. Run Java Spring Boot Backend
```bash
cd backend
mvn clean install
mvn spring-boot:run
```
*The backend API starts on `http://localhost:8080`. On boot, it automatically migrates database schemas in-memory and seeds the default settings and administrator account.*

### 3. Run React Dashboard UI
```bash
cd frontend
npm install
npm run dev
```
*Open `http://localhost:5173` in your browser.*

---

## 🔑 Default Sign In Credentials

Use the default seeded user to access the operations panels:
- **Email:** `admin@nexovra.com`
- **Password:** `admin123`
- **Access Level:** `ADMIN`

---

## 📡 REST API Specifications

### Authentication
- `POST /api/auth/register` - Create analyst account (requires Name, Email, Password, Role)
- `POST /api/auth/login` - Authenticate and retrieve JWT Bearer token

### Metrics & Telemetry
- `POST /api/monitoring` - Push new telemetry packet (Public)
- `GET /api/monitoring` - List telemetry history (Authenticated)
- `GET /api/monitoring/{id}` - Fetch single telemetry detail (Authenticated)

### Anomalies & Outliers
- `POST /api/anomalies/demo` - Push manual override telemetry and execute ML check (Public)
- `GET /api/anomalies` - List detected anomalies (Authenticated)

### Incidents Queue
- `GET /api/incidents` - List incidents log (Authenticated)
- `POST /api/incidents/{id}/acknowledge` - Change incident state to ACKNOWLEDGED (Authenticated)
- `POST /api/incidents/{id}/resolve` - Change incident state to RESOLVED (Authenticated)

### System Settings
- `GET /api/settings` - Retrieve current threshold values and channels (Authenticated)
- `PUT /api/settings` - Update score limits and toggle notification parameters (Authenticated)

---

## 🐳 Containerized Deployment (Docker)

To spin up all services (Backend, FastAPI, and React Dashboard) inside isolated networks:
```bash
docker-compose up --build
```
Once initialized, log in on the UI served at `http://localhost:3000`.