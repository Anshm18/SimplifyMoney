# SimplifyMoney - Microservices Based Gold Purchase Platform

A distributed microservices architecture application for managing gold purchase transactions with real-time monitoring using Prometheus and Grafana.

![Grafana Dashboard](./grafana.png)

---

## 📑 Table of Contents

1. [Architecture Overview](#-architecture-overview)
   - [Microservices Architecture Flow](#microservices-architecture-flow)
   - [Services Architecture Diagram](#services-architecture-diagram)
   - [Internal Service Architecture](#internal-service-architecture-layered-pattern)
2. [Services & Ports](#-services--ports)
3. [Individual Service Architecture](#-individual-service-architecture)
   - [SimplifyMoney Service](#1-simplifymoney-service-8290)
   - [Transaction Service](#2-transaction-service-8180)
   - [Partner Service](#3-partner-service-8080)
4. [Technology Stack](#-technology-stack)
5. [Prerequisites](#-prerequisites)
6. [Project Structure](#-project-structure)
7. [Setup & Installation](#-setup--installation)
8. [API Endpoints](#-api-endpoints)
   - [User Management](#user-management)
   - [Transaction Management](#transaction-management)
   - [Partner Service](#partner-service)
9. [Transaction Flow](#-transaction-flow)
10. [Monitoring](#-monitoring)
11. [Testing with Postman](#-testing-with-postman)
12. [Configuration Files](#-configuration-files)
13. [Development Notes](#-development-notes)
15. [Contributing](#-contributing)
16. [Author](#-author)

---

## 🏗️ Architecture Overview

This project implements a microservices-based system for gold purchase transactions with service discovery, API gateway, and comprehensive monitoring.

### Microservices Architecture Flow
1. User interacts with **API Gateway**
2. Gateway routes requests to **SimplifyMoney Service**
3. SimplifyMoney Service fetches gold prices from **Partner Service** (using OpenFeign)
4. SimplifyMoney Service initiates payment via **Transaction Service**
5. Transaction details are stored in **MongoDB**
6. Transaction execution updates status (successful/unsuccessful)

### Services Architecture Diagram
```
┌─────────────────┐
│   API Gateway   │ :8765
└────────┬────────┘
         │
    ┌────┴────┐
    │         │
┌───▼────┐ ┌─▼──────────────┐
│ Eureka │ │ SimplifyMoney  │ :8290
│ Server │ │    Service     │
│ :8761  │ └─┬──────────┬───┘
└────────┘   │          │
         ┌───▼───┐  ┌───▼────────┐
         │Partner│  │Transaction │
         │Service│  │  Service   │
         │ :8080 │  │   :8180    │
         └───────┘  └────────────┘
                         │
                    ┌────▼─────┐
                    │ MongoDB  │
                    └──────────┘
```

### Internal Service Architecture (Layered Pattern)

Each microservice follows a **4-tier layered architecture**:

```
┌──────────────────────────────────────┐
│         CONTROLLER LAYER             │
│  (REST Endpoints, Request Handling)  │
│  - @RestController                   │
│  - @RequestMapping                   │
│  - Input Validation                  │
└──────────────┬───────────────────────┘
               │
               ▼
┌──────────────────────────────────────┐
│          SERVICE LAYER               │
│    (Business Logic, Orchestration)   │
│  - @Service                          │
│  - Business Rules                    │
│  - Transaction Management            │
│  - Feign Client Calls                │
└──────────────┬───────────────────────┘
               │
               ▼
┌──────────────────────────────────────┐
│           DAO LAYER                  │
│  (Data Access Object - Document)     │
│  - @Repository                       │
│  - MongoDB Document Operations       │
│  - CRUD Operations                   │
└──────────────┬───────────────────────┘
               │
               ▼
┌──────────────────────────────────────┐
│         DATABASE LAYER               │
│      (MongoDB - NoSQL Document)      │
│  - Collections                       │
│  - Documents (JSON-like)             │
│  - Indexes                           │
└──────────────────────────────────────┘
```

## 🚀 Services & Ports

| Service | Port | Description |
|---------|------|-------------|
| API Gateway | 8765 | Entry point for all client requests |
| Eureka Server | 8761 | Service discovery and registration |
| SimplifyMoney Service | 8290 | Core business logic for transactions |
| Transaction Service | 8180 | Payment processing and execution |
| Partner Service | 8080 | Gold price provider |

---

## 🔧 Individual Service Architecture

### 1. SimplifyMoney Service (:8290)

```
┌─────────────────────────────────────────────┐
│         SimplifyMoneyController             │
│  (/api/getAllUsers, /api/getUser/{id},     │
│   /api/createTransaction)                   │
└──────────────────┬──────────────────────────┘
                   │
                   ▼
┌─────────────────────────────────────────────┐
│         SimplifyMoneyService                │
│  - getAllUsers()                            │
│  - getUserById()                            │
│  - createTransaction()                      │
│  - initiatePayment()                        │
│  - executePayment()                         │
│  [Calls PartnerService, TransactionService] │
└──────────────────┬──────────────────────────┘
                   │
                   ▼
┌─────────────────────────────────────────────┐
│         UserDAO / TransactionDAO            │
│  (Document-based DAO)                       │
│  - findAll() → returns all documents        │
│  - findByUserId() → query document by field │
│  - save() → insert/update document          │
│  - updateTransactionStatus() → update doc   │
└──────────────────┬──────────────────────────┘
                   │
                   ▼
┌─────────────────────────────────────────────┐
│              MongoDB (NoSQL)                │
│  Collections: users, transactions           │
│  Documents stored in BSON format            │
└─────────────────────────────────────────────┘
```

**Key Components:**
- **Controller:** Handles user and transaction endpoints
- **Service:** Orchestrates transaction flow, calls Partner & Transaction services
- **DAO:** UserDAO, TransactionDAO for MongoDB document operations
- **Models:** User, Transaction entities with Lombok annotations (`@Data`, `@Document`)

---

### 2. Transaction Service (:8180)

```
┌─────────────────────────────────────────────┐
│         TransactionController               │
│  (/transaction/initiate,                    │
│   /transaction/execute)                     │
└──────────────────┬──────────────────────────┘
                   │
                   ▼
┌─────────────────────────────────────────────┐
│         TransactionService                  │
│  - initiateTransaction()                    │
│  - executeTransaction()                     │
│  - generateRandomSuccess()                  │
│  - updateStatus()                           │
└──────────────────┬──────────────────────────┘
                   │
                   ▼
┌─────────────────────────────────────────────┐
│         TransactionDAO                      │
│  (Document-based DAO)                       │
│  - save() → insert document                 │
│  - findByTransactionId() → find document    │
│  - updateStatus() → update document field   │
└──────────────────┬──────────────────────────┘
                   │
                   ▼
┌─────────────────────────────────────────────┐
│         MongoDB (NoSQL Document DB)         │
│  Collection: transactions                   │
│  Each transaction is a document             │
└─────────────────────────────────────────────┘
```

**Key Components:**
- **Controller:** Exposes initiate and execute endpoints
- **Service:** Handles payment logic, random success/failure generation
- **DAO:** TransactionDAO for MongoDB document persistence
- **Models:** Transaction entity with `@Document` annotation for MongoDB

---

### 3. Partner Service (:8080)

```
┌─────────────────────────────────────────────┐
│         PartnerController                   │
│  (/gold_price)                              │
└──────────────────┬──────────────────────────┘
                   │
                   ▼
┌─────────────────────────────────────────────┐
│         PartnerService                      │
│  - getGoldPrice()                           │
│  - generateRandomPrice(15000, 20000)        │
└─────────────────────────────────────────────┘
                   │
                   ▼
               (No DAO)
        Returns Random Price
        (Stateless Service)
```

**Key Components:**
- **Controller:** Provides gold price endpoint
- **Service:** Generates random gold price between ₹15,000 - ₹20,000
- **DAO:** Not required (stateless service, no database interaction)

---

## 🛠️ Technology Stack

- **Framework:** Spring Boot
- **Service Discovery:** Eureka (Spring Cloud)
- **API Gateway:** Spring Cloud Gateway
- **Client-Side Load Balancing:** OpenFeign
- **Database:** MongoDB (NoSQL Document Database)
- **Data Access:** Spring Data MongoDB (Document-based DAO)
- **Monitoring:** Prometheus + Grafana
- **Code Simplification:** Lombok
- **API Testing:** Postman
- **IDE:** IntelliJ IDEA (recommended), Eclipse compatible
- **Architecture Pattern:** Controller → Service → DAO → DB (4-tier layered architecture)

---

## 📋 Prerequisites

- Java 11 or higher
- MongoDB (running on default port 27017)
- Maven 3.6+
- Prometheus (for metrics collection)
- Grafana (for visualization)
- Postman (for API testing)

---

## 📁 Project Structure

```
simplify-money/
├── api-gateway/
│   ├── src/main/java/
│   │   └── com/Gateway/Gateway
│   │       ├── GatewayApplication.java
│   └── resources
|           ├── application.properties
│
├── eureka-server/
│   ├── src/main/java/
│   │   └── com/EurekaServer/EurekaServer
│   │       └── EurekaServerApplication.java
│   └── resources
|           ├── application.properties
│
├── simplify-money-service/
│   ├── src/main/java/
│   │   └── com/SimplifyMoneyServeice
|   |         /SimplifyMoneyServeice
│   │       ├── controller/
│   │       │   └── SimplifyController.java
│   │       ├── service/
│   │       │   └── SimplifyService.java
│   │       ├── dto/
│   │       │   ├── PaymentMode.java              
│   │       │   └── PaymentStatus.java
│   │       │   └── UserWrapper.java
│   │       │   └── ExecutePayment.java
│   │       │   └── PaymentDB.java
│   │       │   └── UserPayment.java
│   │       ├── repo/
│   │       │   ├── TransactionDocument.java
│   │       │   └── TransactionDB.java
│   │       └── Feign/
│   │           ├── GoldPrice.java
│   │           └── Transaction.java
│   └── resources
|           ├── application.properties
│
├── transaction-service/
│   ├── src/main/java/
│   │   └── com/TransactionService/TransactionService
│   │       ├── controller/
│   │       │   └── TransactionController.java
│   │       ├── service/
│   │       │   └── TransactionService.java
│   │       ├── dto/
│   │       │   └── UserPayment.java
│   │       │   └── ExecutePayment.java
│   └── resources
|           ├── application.properties
│
├── partner-service/
│   ├── src/main/java/
│   │   └── com/partner/
│   │       ├── controller/
│   │       │   └── PartnerController.java
│   │       └── service/
│   │           └── PartnerService.java
│   └── resources
|           ├── application.properties
│
├── prometheus.yml          # Prometheus configuration (root level)
├── grafana-dashboard.png   # Dashboard screenshot
└── README.md
```

**Note:** `prometheus.yml` is located at the root level, outside of all service directories.

---

## ⚙️ Setup & Installation

### 1. Clone the Repository
```bash
git clone https://github.com/yourusername/simplify-money.git
cd simplify-money
```

### 2. Configure MongoDB
Ensure MongoDB is running on `localhost:27017`

```bash
# Start MongoDB
mongod

# Verify MongoDB is running
mongo --eval "db.version()"
```

### 3. Configure Prometheus
The `prometheus.yml` file is already configured at the root level. Update targets if needed:
```yaml
scrape_configs:
  - job_name: 'spring-boot-services'
    metrics_path: '/actuator/prometheus'
    static_configs:
      - targets: ['localhost:8290', 'localhost:8180', 'localhost:8080', 'localhost:8765']
```

### 4. Start Services (Important: Follow this order)

**IMPORTANT:** Services must be started in the following sequence:

```bash
# 1. Start Eureka Server first
cd eureka-server
mvn spring-boot:run

# 2. Start Partner Service
cd ../partner-service
mvn spring-boot:run

# 3. Start Transaction Service
cd ../transaction-service
mvn spring-boot:run

# 4. Start SimplifyMoney Service
cd ../simplify-money-service
mvn spring-boot:run

# 5. Start API Gateway last
cd ../api-gateway
mvn spring-boot:run
```

Wait for each service to fully start and register with Eureka before starting the next one.

### 5. Start Monitoring Stack

```bash
# Start Prometheus
prometheus --config.file=prometheus.yml

# Start Grafana (default: http://localhost:3000)
# Default credentials: admin/admin
```

---

## 📡 API Endpoints

All requests go through the API Gateway at `http://localhost:8765`

### 🔧 Testing with Postman

**Important:** When using Postman for API testing:
- Set request body format to **raw**
- Select **JSON** from the dropdown next to raw
- All request bodies should be in JSON format

### User Management

#### Get All Users
```http
GET http://localhost:8765/simplifymoneyservice/api/getAllUsers
```

**Postman Configuration:**
- Method: `GET`
- No request body required

**Response Example:**
```json
[
  {
    "userId": 1,
    "name": "John Doe",
    "email": "john@example.com",
    "balance": 50000.0
  }
]
```

---

#### Get User by ID
```http
GET http://localhost:8765/simplifymoneyservice/api/getUser/{userId}
```

**Postman Configuration:**
- Method: `GET`
- Replace `{userId}` with actual user ID (e.g., `1`)
- No request body required

**Example:**
```
GET http://localhost:8765/simplifymoneyservice/api/getUser/1
```

**Response Example:**
```json
{
  "userId": 1,
  "name": "John Doe",
  "email": "john@example.com",
  "balance": 50000.0,
  "transactions": [...]
}
```

---

### Transaction Management

#### Create Transaction
```http
POST http://localhost:8765/simplifymoneyservice/api/createTransaction
Content-Type: application/json
```

**Postman Configuration:**
- Method: `POST`
- Body → **raw** → **JSON**

**Request Body:**
```json
{
  "userId": 1,
  "paymentMode": "upi",
  "PurchaseValue": 0.0
}
```

**Payment Mode Options:** `"upi"`, `"net-banking"`, `"card"`

**Response:** Returns transaction ID
```json
{
  "transactionId": "550e8400-e",
  "status": "created"
}
```

---

#### Confirm Purchase
```http
POST http://localhost:8765/simplifymoneyservice/api/createTransaction
Content-Type: application/json
```

**Postman Configuration:**
- Method: `POST`
- Body → **raw** → **JSON**

**Request Body:**
```json
{
  "userId": 1,
  "transactionId": "550e8400-e"
}
```

Replace the `transactionId` with the actual transaction ID received from the previous step.

---

#### Initiate Payment
```http
POST http://localhost:8765/transactionservice/transaction/initiate
Content-Type: application/json
```

**Postman Configuration:**
- Method: `POST`
- Body → **raw** → **JSON**

**Request Body:**
```json
{
  "userId": 1,
  "cost": 17500.0,
  "transaction_id": "550e8400-e",
  "paymentMode": "upi"
}
```

**Payment Mode Options:** `"upi"`, `"net-banking"`, `"card"`

**Response:** 
```json
{
  "transactionId": "550e8400-e",
  "status": "PENDING",
  "message": "Transaction initiated successfully"
}
```

---

#### Execute Payment
```http
POST http://localhost:8765/transactionservice/transaction/execute
Content-Type: application/json
```

**Postman Configuration:**
- Method: `POST`
- Body → **raw** → **JSON**

**Request Body:**
```json
{
  "userId": 1,
  "transactionId": "550e8400-e"
}
```

**Response:** Returns boolean (randomly generates success/failure for this assignment)
```json
{
  "success": true,
  "status": "SUCCESSFUL",
  "message": "Payment executed successfully"
}
```

---

### Partner Service

#### Get Gold Price
```http
GET http://localhost:8765/partnerservice/gold_price
```

**Postman Configuration:**
- Method: `GET`
- No request body required

**Response:** Random price between ₹15,000 and ₹20,000
```json
{
  "goldPrice": 17500.0,
  "currency": "INR",
  "unit": "per gram"
}
```

---

## 🔄 Transaction Flow

### Complete Purchase Flow with Layer Interactions:

```
1. User Request → API Gateway (:8765)
   └─→ Routes to SimplifyMoney Service (:8290)

2. SimplifyMoneyController
   └─→ SimplifyMoneyService.createTransaction()
       ├─→ Feign Client → PartnerService.getGoldPrice()
       │   └─→ PartnerController → PartnerService → Returns ₹15,000-20,000
       │
       ├─→ Calculate total cost
       │
       ├─→ Feign Client → TransactionService.initiateTransaction()
       │   └─→ TransactionController → TransactionService
       │       └─→ TransactionDAO.save() → MongoDB (insert document with status: PENDING)
       │
       └─→ TransactionDAO.save() → MongoDB (store transaction document)

3. User calls Execute Transaction
   └─→ SimplifyMoneyController
       └─→ SimplifyMoneyService.executeTransaction()
           └─→ Feign Client → TransactionService.execute()
               └─→ TransactionController → TransactionService
                   ├─→ Generate random success/failure
                   └─→ TransactionDAO.updateStatus() → MongoDB
                       └─→ Update document field: status (SUCCESSFUL or FAILED)

4. SimplifyMoneyService updates local transaction
   └─→ TransactionDAO.updateStatus() → MongoDB (update document)
```

### Key Features:
- **Unique Transaction IDs:** Generated using UUID
- **No Transaction Locking:** Supports high-concurrency scenarios
- **Pending Transactions:** Multiple users can have pending transactions simultaneously
- **Random Success/Failure:** For assignment purposes, transaction success is randomly generated
- **Layered Architecture:** Each operation flows through Controller → Service → DAO → MongoDB Document
- **Document-based Storage:** All data stored as JSON-like documents in MongoDB collections

---

## 📊 Monitoring

### Prometheus Metrics
Access metrics at: `http://localhost:9090`

**Available Metrics:**
- JVM memory usage
- HTTP request rates
- Database connection pool stats
- Custom business metrics

### Grafana Dashboards
1. Access Grafana: `http://localhost:3000`
2. Login with default credentials (admin/admin)
3. Import dashboards for Spring Boot applications
4. Monitor service health, request rates, and response times

**Dashboard Panels:**
- Service Health Status
- Request Rate (req/sec)
- Response Time (ms)
- Error Rate
- Database Query Performance

![Grafana Dashboard](./grafana.png)

---


#### Get All Pending Transactions for a User:
```javascript
// Uses compound index (userId + status)
db.transactions.find({ "userId": 1, "status": "PENDING" })
```

#### Get Recent Failed Transactions (Admin Dashboard):
```javascript
// Uses compound index (status + createdAt)
db.transactions.find({ "status": "FAILED" })
               .sort({ "createdAt": -1 })
               .limit(100)
```
---

## 🧪 Testing with Postman

### Complete Test Flow:

#### Step 1: Get All Users
- **Method:** GET
- **URL:** `http://localhost:8765/simplifymoneyservice/api/getAllUsers`
- **Expected Response:** List of all users

---

#### Step 2: Create Transaction
- **Method:** POST
- **URL:** `http://localhost:8765/simplifymoneyservice/api/createTransaction`
- **Body (raw → JSON):**
```json
{
  "userId": 1,
  "paymentMode": "upi",
  "PurchaseValue": 0.0
}
```
- **Expected Response:** Transaction ID
- **Action:** Copy the `transactionId` from response for next steps

---

#### Step 3: Get Gold Price
- **Method:** GET
- **URL:** `http://localhost:8765/partnerservice/gold_price`
- **Expected Response:** Gold price between ₹15,000 - ₹20,000

---

#### Step 4: Initiate Payment
- **Method:** POST
- **URL:** `http://localhost:8765/transactionservice/transaction/initiate`
- **Body (raw → JSON):**
```json
{
  "userId": 1,
  "cost": 17500.0,
  "transaction_id": "your-transaction-id-from-step-2",
  "paymentMode": "upi"
}
```
- **Expected Response:** Transaction status "PENDING"

---

#### Step 5: Execute Transaction
- **Method:** POST
- **URL:** `http://localhost:8765/transactionservice/transaction/execute`
- **Body (raw → JSON):**
```json
{
  "userId": 1,
  "transactionId": "your-transaction-id-from-step-2"
}
```
- **Expected Response:** Success/Failure (randomly generated)

---

#### Step 6: Verify User Transactions
- **Method:** GET
- **URL:** `http://localhost:8765/simplifymoneyservice/api/getUser/1`
- **Expected Response:** User details with updated transaction list

---

### Postman Collection Structure:

```
SimplifyMoney API
├── User Management
│   ├── Get All Users
│   └── Get User By ID
├── Transaction Flow
│   ├── Create Transaction
│   ├── Initiate Payment
│   └── Execute Payment
└── Partner Service
    └── Get Gold Price
```

### Postman Environment Variables:

Create an environment with these variables:
```json
{
  "base_url": "http://localhost:8765",
  "user_id": "1",
  "transaction_id": "{{$guid}}",
  "payment_mode": "upi"
}
```

---

## 🔧 Configuration Files

### application.yml (SimplifyMoney Service)
```yaml
server:
  port: 8290

spring:
  application:
    name: simplify-money-service
  data:
    mongodb:
      host: localhost
      port: 27017
      database: simplify_money_db

eureka:
  client:
    serviceUrl:
      defaultZone: http://localhost:8761/eureka/

management:
  endpoints:
    web:
      exposure:
        include: prometheus, health, info
```

### prometheus.yml (Root Level)
```yaml
global:
  scrape_interval: 15s

scrape_configs:
  - job_name: 'spring-boot-services'
    metrics_path: '/actuator/prometheus'
    static_configs:
      - targets: 
          - 'localhost:8290'  # SimplifyMoney Service
          - 'localhost:8180'  # Transaction Service
          - 'localhost:8080'  # Partner Service
          - 'localhost:8765'  # API Gateway
```

---

## 📝 Development Notes

- **IDE:** Developed using IntelliJ IDEA (Eclipse compatible)
- **Lombok:** Used for reducing boilerplate code (getters, setters, constructors)
  - `@Data` - Generates getters, setters, toString, equals, hashCode
  - `@NoArgsConstructor` - Generates no-argument constructor
  - `@AllArgsConstructor` - Generates constructor with all fields
  - `@Builder` - Implements builder pattern
- **Layer Architecture:** Controller → Service → DAO → Database (strict separation of concerns)
- **Database Type:** MongoDB (NoSQL Document Database) - not relational
- **DAO Pattern:** Works with MongoDB documents, not SQL tables
- **Document Annotations:** 
  - `@Document(collection = "collectionName")` for entity classes
  - `@Id` for document IDs (usually String for MongoDB ObjectId)
  - `@Indexed` for creating database indexes
  - `@CompoundIndex` for multi-field indexes
- **Inter-Service Communication:** OpenFeign for synchronous REST calls
- **API Testing:** Postman with raw JSON request bodies
- **UUID Generation:** `UUID.randomUUID().toString()` for unique transaction IDs

### Code Example with Lombok:
```java
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Document(collection = "transactions")
public class Transaction {
    @Id
    private String id;
    
    @Indexed(unique = true)
    private String transactionId;
    
    private Long userId;
    private Double cost;
    private String paymentMode;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
```

---

## ⚠️ Important Notes

1. **Start services in the specified order** for proper service registration
   - Eureka Server → Partner Service → Transaction Service → SimplifyMoney Service → API Gateway

2. **Ensure MongoDB is running** before starting any service
   ```bash
   # Check if MongoDB is running
   mongosh --eval "db.version()"
   ```

3. **Transaction success/failure is randomly generated** for demonstration purposes
   - Not based on actual balance validation
   - Simulates real-world transaction uncertainty

4. **No transaction locking mechanism** - designed for high concurrency
   - Multiple users can have pending transactions
   - No database locks on transaction records
   - Optimized for high throughput

5. **Each transaction gets a unique UUID**
   - Generated using `UUID.randomUUID()`
   - Ensures global uniqueness across distributed systems

6. **When using Postman:** Always use **raw** format with **JSON** selected for request bodies

7. **Each service strictly follows the Controller → Service → DAO → DB architecture**

8. **Database is MongoDB (NoSQL)** 
   - All data stored as documents in collections
   - Schema-less, flexible structure
   - BSON format (Binary JSON)

9. **DAO layer works with documents**, not relational tables or rows

10. **Indexes are critical for performance**
    - Create indexes on frequently queried fields
    - Use compound indexes for multi-field queries
    - Monitor index usage with MongoDB explain plans

11. **Lombok reduces boilerplate** 
    - Enable annotation processing in your IDE
    - Install Lombok plugin for IntelliJ/Eclipse

12. **Monitor service health** via Eureka Dashboard at `http://localhost:8761`

---

## 🤝 Contributing

We welcome contributions to improve SimplifyMoney!

### How to Contribute:

1. **Fork the repository**
   ```bash
   git clone https://github.com/yourusername/simplify-money.git
   ```

2. **Create your feature branch**
   ```bash
   git checkout -b feature/AmazingFeature
   ```

3. **Make your changes**
   - Follow the existing code style
   - Add tests for new features
   - Update documentation as needed

4. **Commit your changes**
   ```bash
   git commit -m 'Add some AmazingFeature'
   ```

5. **Push to the branch**
   ```bash
   git push origin feature/AmazingFeature
   ```

6. **Open a Pull Request**
   - Provide a clear description of changes
   - Reference any related issues
   - Ensure all tests pass

### Contribution Guidelines:
- Follow the Controller → Service → DAO → DB architecture
- Write unit tests for new features
- Update README.md for new endpoints or features
- Use Lombok annotations appropriately
- Maintain consistent code formatting

---

## 👨‍💻 Author

**Your Name**
- GitHub: [@Anshm18](https://github.com/Anshm18)
- LinkedIn: [Your LinkedIn](https://github.com/Anshm18/Anshm18/blob/main/www.linkedin.com/in/ansh-malhotra-933171213)
- Email: anshmalhotra328@gmail.com

---

**Happy Coding! 🚀**

---

**Last Updated:** February 2024  
**Version:** 1.0.0