# 🛒 E-Commerce Application (Spring Boot)

A production-ready **E-Commerce backend** built using **Spring Boot**, following clean architecture and enterprise-grade design practices inspired by companies like **Flipkart** and **Amazon**.

---

## 🚀 Features

- 🔐 **JWT Authentication** (Login, Signup, Refresh Token, Logout)
- 👥 **Role-Based Access Control (RBAC)**
- 🏷 **Product Management** (CRUD, Filtering, Search, Pagination)
- 🧾 **Order & Cart Management**
- 📦 **Inventory & Stock Handling**
- 💳 **Payment Gateway Ready** (plug-in structure)
- 💬 **Global Exception Handling & Logging**
- 📧 **Email Alerts** for critical system errors
- 🧠 **DTO–Entity Mapping** using ModelMapper / Manual Mapper
- ⚙️ **Modular Layered Architecture**
- 📘 **Swagger / OpenAPI 3** documentation
- 🧩 **MySQL / PostgreSQL Compatible**

---

## 🧱 Architecture Overview


- **Controller** – Handles REST API endpoints  
- **Service** – Business logic layer  
- **Repository** – Database access via JPA  
- **DTOs / Mappers** – Clean data transfer between layers  
- **Exception & Logging** – Centralized error handling and request logging  

---

## 🧰 Tech Stack

| Layer | Technology |
|-------|-------------|
| Language | Java 17+ |
| Framework | Spring Boot 3.x |
| Security | Spring Security + JWT |
| Database | MySQL / PostgreSQL |
| ORM | Hibernate / JPA |
| Docs | Swagger / OpenAPI |
| Build Tool | Maven |
| Logging | SLF4J + Logback |
| Email | JavaMailSender |

---

## ⚙️ Setup & Installation

### 1️⃣ Clone Repository
```bash
git clone https://github.com/<your-username>/ecommerce-app.git
cd ecommerce-app
