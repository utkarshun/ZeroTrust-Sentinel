# 🛡️ ZeroTrust Sentinel
> **An Enterprise-Grade Real-Time Threat Intelligence & Mitigation Platform**

![Java](https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-6DB33F?style=for-the-badge&logo=spring-boot&logoColor=white)
![Angular](https://img.shields.io/badge/Angular-DD0031?style=for-the-badge&logo=angular&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-2496ED?style=for-the-badge&logo=docker&logoColor=white)

ZeroTrust Sentinel is a full-stack cybersecurity dashboard engineered to ingest, analyze, and actively mitigate malicious network payloads in real time. Built on a modernized Spring Boot architecture with an Angular SPA, it provides live WebSocket streaming for instantaneous threat visibility and implements zero-trust JWT authentication.

## ✨ Core Features
- 🛰️ **Live Log Ingestion API**: A dedicated ingestion endpoint allowing SIEMs, routers, and web servers to stream logs directly into the analysis engine.
- ⚡ **Real-Time WebSockets**: Bypasses traditional HTTP polling by broadcasting `NEW_THREAT` events to the frontend the exact millisecond an anomaly is correlated.
- 🛑 **Active Auto-Mitigation**: Automatically blocklists IP addresses that reach `HIGH` or `CRITICAL` risk scores, maintaining an active defense posture.
- 🔐 **Zero-Trust Architecture (JWT)**: Fully secured backend APIs and Angular routing utilizing stateless JSON Web Tokens.
- 🐳 **1-Click Containerization**: Fully orchestratable deployment with multi-stage Docker builds and custom NGINX routing for seamless cloud scaling.

## 🏗️ System Architecture
* **Frontend**: Angular 17+, RxJS (WebSockets), Custom Glassmorphic CSS UI
* **Backend**: Java 21, Spring Boot 3.3+, Spring Security, jJWT
* **Orchestration**: Docker, Docker Compose, Nginx Alpine

## 🚀 Quick Start (Using Docker)
The absolute easiest way to spin up the architecture is via Docker. Ensure Docker Desktop is running.

```bash
# 1. Clone the repository
git clone https://github.com/utkarshun/ZeroTrust-Sentinel.git

# 2. Navigate to the project root
cd ZeroTrust-Sentinel

# 3. Spin up the cluster
docker-compose up --build -d
```
Navigate your browser to `http://localhost`.

**Default Administrator Credentials**:
- **Username**: `admin`
- **Password**: `admin123`

## 💻 Local Development
If you wish to aggressively develop or extend the features without Docker containerization:

### 1. Backend (Spring Boot)
```bash
cd sentinelsec-backend
./mvnw spring-boot:run
```
*(Runs on localhost:8080)*

### 2. Frontend (Angular)
```bash
cd sentinelsec-frontend
npm install
npm start
```
*(Runs on localhost:4200)*
