# NEXOVRA - Running Locally

## Prerequisites
1. Java 21 installed
2. Maven 3.8+ installed
3. MySQL 8.0+ installed and running
4. Python 3.9+ (for ML service)
5. Node.js (for frontend, if building)

## Step-by-Step Setup

### 1. Database Setup
First, create the database in MySQL:
```sql
CREATE DATABASE nexovra_db;
USE nexovra_db;

-- The tables will be created automatically via JPA/Hibernate
```

Update your database credentials in `backend/src/main/resources/application.yml`:
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/nexovra_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
    username: root
    password: your_password_here
```

### 2. Build the Backend
Navigate to the backend directory and build:
```bash
cd "C:\Users\iamma\Downloads\New folder\NEXOVRA\backend"
mvn clean install
```

### 3. Run the Application
After building, run the Spring Boot application:
```bash
mvn spring-boot:run
```

The backend will start on `http://localhost:8080`

### 4. ML Service Setup (Optional)
If you want to set up the Python ML service separately:
```bash
cd "C:\Users\iamma\Downloads\New folder\NEXOVRA\ml-service"
pip install -r requirements.txt
uvicorn main:app --host 0.0.0.0 --port 8000
```

### 5. Test the API Endpoints

Once running, you can test these endpoints:

**Create Monitoring Event:**
```bash
curl -X POST http://localhost:8080/api/monitoring \
  -H "Content-Type: application/json" \
  -d '{
    "timestamp": "2026-08-13T10:42:31",
    "cpuUsage": 97.8,
    "memoryUsage": 94.2,
    "diskUsage": 71.4,
    "requestCount": 9500,
    "responseTime": 2840,
    "errorRate": 41.7,
    "activeUsers": 920
  }'
```

**Get Dashboard Summary:**
```bash
curl http://localhost:8080/api/dashboard/summary
```

### 6. Docker Setup (Alternative)
If you prefer to use Docker:
```bash
cd "C:\Users\iamma\Downloads\New folder\NEXOVRA"
docker-compose up --build
```
This will start all services including MySQL, backend, and ML service.

## Project Structure
- `backend/` - Java Spring Boot application
- `ml-service/` - Python FastAPI ML service 
- `frontend/` - React dashboard (would be implemented separately)
- `docker-compose.yml` - Docker orchestration

## API Endpoints
- `/api/monitoring` - Create monitoring events
- `/api/anomalies` - Get anomaly detection results
- `/api/dashboard/summary` - Dashboard statistics
- `/api/alerts` - Alert management

The system will automatically:
1. Validate incoming data
2. Process features for ML model
3. Detect anomalies using Isolation Forest (simulated)
4. Classify severity levels
5. Send alerts via email or Slack
6. Store results in database
7. Display on dashboard