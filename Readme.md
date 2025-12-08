# Employee & HR Onboarding Portal

## Overview
This project is a full‑stack microservices‑based Employee and HR Onboarding Portal designed to manage the complete lifecycle of employee onboarding, profile updates, visa status tracking, and housing management. The platform includes dedicated interfaces for Employees and HR staff, built using **React**, **Spring Boot microservices**, **Eureka**, **Spring Cloud Gateway**, **Spring Cloud Config**, **AWS RDS**, **MongoDB Atlas**, **AWS S3**, and **RabbitMQ**.

This README provides an architectural overview, setup instructions, service descriptions, and technology details.

---

## Key Features
### **Employee Portal**
- Registration via HR‑generated token
- Login & authentication
- Full onboarding workflow with required document uploads
- S3‑based storage for all documents (license, visa docs, profile images)
- Personal Information view & edit
- Visa status tracking (including OPT & STEM OPT workflows)
- Housing assignment and facility issue reporting

### **HR Portal**
- Login with HR role
- Application review and approval workflow
- Registration token generation & automatic email sending
- Visa status management & document review
- Employee profile search & summary views
- House management (add, view, delete properties)
- Facility report management

---

## Microservices Architecture
The platform uses a distributed microservices architecture with the following components:

### **Core Services**
- **Employee Service** – manages employee profile, onboarding form, contact information, document metadata
- **Application Service** – handles onboarding applications, comments, validation, HR review workflow
- **Housing Service** – manages houses, facility reports, and employee housing assignments
- **Email Service** – sends system emails (registration tokens, application decisions, visa notifications)
  - Uses **RabbitMQ** for asynchronous messaging
  - Consumes messages published by other microservices

### **Utility Services**
- **Eureka Server** – service discovery
- **API Gateway** – routes requests to microservices
- **Spring Cloud Config Server** – externalized config management

### **Authentication Server (Standalone)**
- Handles login, role‑based access, token verification
- Exists *outside* the microservices ecosystem

---

## Technologies Used
### **Frontend**
- React 18.2.0
- Axios
- React Router
- JWT Authentication handling


### **Backend (Microservices)**
- Spring Boot 3+
- Maven
- Spring Cloud:
  - **OpenFeign** for inter‑service communication
  
- Spring Security
- Spring Data JPA (MySQL – AWS RDS)
- Spring Data MongoDB (MongoDB Atlas)
- Hibernate ORM
- JUnit, Mockito, Jacoco (approx. 50% coverage for service layer)
- Spring AOP for centralized exception handling

### **Infrastructure**
- AWS RDS (MySQL)
- MongoDB Atlas
- AWS S3 for file storage
- RabbitMQ for messaging (used by Email Service)

---

## Service‑to‑Service Communication
### **Used:**
- **Spring Cloud OpenFeign** for synchronous HTTP communication
- **RabbitMQ** for asynchronous communication between services


## Project Structure
```
project-root/
│
├── api-gateway/
├── eureka-server/
├── config-server/
│
├── authentication-server/
│
├── employee-service/
├── application-service/
├── housing-service/
├── email-service/
│
├── frontend/
└── README.md
```

---

## Database Design
The database structure follows the trainer‑provided schema and includes:
### **MySQL (AWS RDS)**
- Employee
- Address
- Contact
- Document metadata
- Onboarding applications
- Visa status data
- Housing assignments
- Facility reports & comments

### **MongoDB Atlas**
- Messaging logs (RabbitMQ debugging)
- Document upload metadata
- Visa document history

---

## Deployment Requirements
### **Prerequisites**
- JDK 17+
- Maven
- Node.js 18+
- AWS S3 bucket configured
- Active AWS RDS & MongoDB Atlas instances

### **Running Services**
1. Start **Config Server**
2. Start **Eureka Server**
3. Start **RabbitMQ** (local or cloud)
4. Start Authentication Server
5. Start microservices (employee, housing, application, email)
6. Start API Gateway
7. Start React frontend

---

## Messaging (RabbitMQ)
The **Email Service** listens to RabbitMQ queues for:
- Registration token emails
- Application approval/rejection emails
- Visa step notifications

Each publishing service uses a unified message model.

---

## File Storage (AWS S3)
Uploaded files include:
- Driver’s license
- Work Authorization documents (I‑20, EAD, passport, etc.)
- Profile avatar

Each service stores only metadata; S3 holds the actual files.

---



## Future Improvements
- Full CI/CD pipeline
- API Gateway rate limiting
- More robust logging & distributed tracing (Zipkin/ELK)
- Improve UI/UX for onboarding flow

---



## API Endpoints

### Authentication Service (External)
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST   | /auth/register | User registration (token required) |
| POST   | /auth/login | Login and return JWT |
| GET    | /auth/verify | Token verification |
| GET    | /auth/roles/{userId} | Get user roles (employee, HR, etc.) |

### Employee Service
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET    | /employee/all | Get personal info for all users |
| GET    | /employee/{userId} | Get personal info for a user |
| PATCH  | /employee/{userId} | Update personal info |
| POST   | /document/upload | Upload file to S3 |
| GET    | /document/download | Download a file by key |
| GET    | /document/preview | Get preview URL of a file |
| DELETE | /document/delete | Delete file from S3 |

### Application Service
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET    | /application/status/{userId} | Begin onboarding form after login (initialize if not exist) |
| GET    | /application/{employeeId} | Get onboarding form data |
| PUT    | /application/{employeeId} | Update onboarding form (User) |
| POST   | /application/{employeeId}/submit | User submits onboarding application |
| GET    | /application?status=PENDING | Get applications by status (HR) |
| PUT    | /application/status/{employeeId} | HR review application |
| GET    | /application/{userId}/digital-documents | List & preview digital documents |
| POST   | /application/{employeeId}/documents/upload | Upload personal documents |
| POST   | /application/digital-documents/upload | Upload digital documents |

## Housing Service
| Method | Endpoint | Description |
|--------|-----------|--------------|
| GET | /housing/{houseId} | Get house details by houseId |
| GET | /facility/report/{houseId}?page={page} | List facility reports by houseId |
| PUT | /facility/report/detail/{employeeId}/ | Get report details by employeeId |

