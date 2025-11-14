# 🏥 Patient Management System — Microservices Architecture

A complete production-ready healthcare management system built using **Spring Boot microservices**, **PostgreSQL**, **Kafka**, **gRPC**, **Docker**, and **API Gateway**.

This project uses a fully modular microservice architecture with **7 independent services**, each with its own **PostgreSQL database**, all orchestrated with **Docker Compose (Production Setup)**.

---

# ✔️ Tech Stack

### **Backend**
- Spring Boot 3.5+
- Spring Security + JWT
- Spring Data JPA (PostgreSQL)
- Spring Cloud Gateway
- Spring Kafka
- gRPC (Billing ↔ Patient communication)

### **Infrastructure**
- Docker & Docker Compose
- Kafka + Zookeeper
- PostgreSQL (7 separate databases)

### **Frontend**
- React + Vite  
- Fully API-integrated Admin Dashboard

---

# 🏗️ Microservices Included

| Service | Port | Description |
|--------|------|-------------|
| **Auth Service** | `4005` | Login, register, JWT auth |
| **Patient Service** | `4000` | Patient CRUD + Kafka producer |
| **Billing Service** | `4001 (REST)` / `9001 (gRPC)` | Billing + gRPC server |
| **Doctor Service** | `4007` | Doctor management |
| **Appointment Service** | `4008` | Appointment booking + Kafka |
| **Notification Service** | `4006` | Consumes Kafka events + sends email |
| **Analytics Service** | `4002` | Consumes patient events |
| **API Gateway** | `4004` | Routes all frontend requests |

Each service has its own **PostgreSQL database**.

---

# 🗄️ Project Structure

patient-management-system-microservices/
│
├── auth-service/
├── patient-service/
├── doctor-service/
├── billing-service/
├── appointment-service/
├── analytics-service/
├── notification-service/
│
├── api-gateway/
│
├── docker-compose.prod.yml
├── .env.prod
├── .gitignore
└── README.md


---

# 🐳 Running the Project (Production Setup)

## 1️⃣ Ensure Docker Desktop is running

## 2️⃣ Create `.env.prod` in project root

POSTGRES_USER=postgres
POSTGRES_PASSWORD=postgres
POSTGRES_DB=postgres

AUTH_PORT=4005
PATIENT_PORT=4000
BILLING_PORT=4001
NOTIFICATION_PORT=4006
APPOINTMENT_PORT=4008
DOCTOR_PORT=4007
ANALYTICS_PORT=4002
GATEWAY_PORT=4004

GRPC_BILLING_PORT=9001

KAFKA_HOST=kafka
KAFKA_PORT=9092

MAIL_USER=your@gmail.com

MAIL_PASS=your_app_password



## 3️⃣ Start the entire microservices system

```bash
docker compose -f docker-compose.prod.yml --env-file .env.prod up --build -d


docker compose -f docker-compose.prod.yml down


📨 Email Notification System

Notification service:

✔ Consumes Kafka events
✔ Sends emails using Gmail SMTP
✔ Uses App Passwords (recommended by Google)

Events consumed:

patient topic

appointment topic

🔁 Service Communication Flow
✔ Event-driven using Kafka

Patient Registered → Kafka → Notification Service

Appointment Booked → Kafka → Notification Service

Patient Updated → Kafka → Analytics Service

✔ gRPC for internal communication

Patient Service → Billing Service (Port 9001)

🌐 API Gateway Routes (Simplified)
Path	Forwards to
/auth/**	Auth Service
/patient/**	Patient Service
/doctor/**	Doctor Service
/billing/**	Billing Service
/appointments/**	Appointment Service
/notification/**	Notification Service
/analytics/**	Analytics Service
🛡️ Authentication

JWT-based authentication

Tokens issued by Auth Service

API Gateway protects all routes using global filters

📊 Admin Dashboard (Frontend)
React-based UI that supports:

Patient management

Doctor management

Appointment booking

Analytics dashboards

Viewing all notifications

JWT authentication

📈 Future Enhancements

Add Redis caching

Replace JWT with Keycloak / OAuth2

Add tracing (Zipkin / Jaeger)

Add centralized logging (ELK Stack)

Deploy to AWS ECS + RDS + MSK

⭐ Contribute / Feedback

If you like the project, give it a ⭐ on GitHub — it motivates further improvements!
