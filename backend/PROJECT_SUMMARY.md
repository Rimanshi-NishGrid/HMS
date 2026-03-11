# HMS Backend — Project Summary

## Overview

Hospital Management System (HMS) backend built with **Spring Boot 3.5**, **Java 21**, and **PostgreSQL**.

---

## Day 1: Project Setup & Foundation

### What You Built

| Item | Description |
|------|-------------|
| **Maven wrapper** | `.mvn/` folder with `mvnw` for running Maven without local install |
| **application.yaml** | YAML config with server port (8080), PostgreSQL datasource (`hms_db`, `hmsadmin`), JPA/Hibernate, JWT config, and logging |
| **Package structure** | Modular layout: `common/`, `module/auth/`, `module/hospital/`, `module/patient/` |
| **Dependencies** | JWT (jjwt 0.11.5), Swagger/OpenAPI (springdoc 2.2.0), Spring Security, JPA, Validation, Web |
| **.gitignore** | Standard Spring/IDE ignores plus `application-local.yaml` |

### Config Highlights

- Database: PostgreSQL on `localhost:5432`, database `hms_db`
- Connection pool: HikariCP (max 10, min 5)
- JPA: `ddl-auto: update`, SQL logging enabled
- JWT secret and expiration configured

---

## Day 2: Database Schema & Entities

### What You Built

#### 1. Common Layer
| File | Purpose |
|------|---------|
| `BaseEntity.java` | Base JPA entity with `id`, `createdAt`, `updatedAt` |
| `Gender.java` | Enum: MALE, FEMALE, OTHER |
| `UserStatus.java` | Enum: ACTIVE, INACTIVE, SUSPENDED |
| `PasswordEncoderConfig.java` | BCrypt `PasswordEncoder` bean for security |
| `DataInitService.java` | `CommandLineRunner` that seeds roles, hospital, and admin user |

#### 2. Hospital Module
| File | Purpose |
|------|---------|
| `Hospital.java` | Entity: hospitalName, address, city, state, pincode, contactNumber, email, status |
| `HospitalRepository.java` | JPA repository with `findByHospitalName()` |

#### 3. Auth Module
| File | Purpose |
|------|---------|
| `Role.java` | Entity: roleName, description |
| `User.java` | Entity: hospital, username, email, passwordHash, firstName, lastName, mobile, status, roles (ManyToMany) |
| `RoleRepository.java` | JPA repository with `findByRoleName()` |
| `UserRepository.java` | JPA repository with `findByUsername()`, `findByEmail()`, `existsBy*()` |

#### 4. Seed Data

- **5 roles:** ADMIN, DOCTOR, NURSE, RECEPTION, PATIENT  
- **1 hospital:** YASHOKALA NARAYAN HEALTH CENTRE' (Mumbai)  
- **1 admin user:** `admin` / `admin123`

### Database Tables

- `hospitals`
- `roles`
- `users`
- `user_roles` (join table for User ↔ Role)

---

## Project Structure

```
backend/
├── .mvn/wrapper/
├── mvnw, mvnw.cmd
├── pom.xml
├── .gitignore
├── PROJECT_SUMMARY.md          ← this file
└── src/
    ├── main/
    │   ├── java/com/hospital/hms/
    │   │   ├── HospitalManagementSystemApplication.java
    │   │   ├── common/
    │   │   │   ├── config/
    │   │   │   │   └── PasswordEncoderConfig.java
    │   │   │   ├── entity/
    │   │   │   │   └── BaseEntity.java
    │   │   │   ├── enums/
    │   │   │   │   ├── Gender.java
    │   │   │   │   └── UserStatus.java
    │   │   │   └── service/
    │   │   │       └── DataInitService.java
    │   │   └── module/
    │   │       ├── auth/
    │   │       │   ├── entity/
    │   │       │   │   ├── Role.java
    │   │       │   │   └── User.java
    │   │       │   └── repository/
    │   │       │       ├── RoleRepository.java
    │   │       │       └── UserRepository.java
    │   │       └── hospital/
    │   │           ├── entity/
    │   │           │   └── Hospital.java
    │   │           └── repository/
    │   │               └── HospitalRepository.java
    │   └── resources/
    │       └── application.yaml
    └── test/
        └── java/com/hospital/hms/
            └── HospitalManagementSystemApplicationTests.java
```

---

## Structure Notes

| Aspect | Notes |
|--------|------|
| **Modular layout** | `common/` for shared code, `module/` for features (auth, hospital, patient) |
| **Layered design** | entity → repository → (service → controller) pattern in place |
| **Base entity** | `BaseEntity` keeps audit fields consistent across entities |
| **Enums** | `Gender` and `UserStatus` in a shared `enums` package |
| **Next** | `module/patient/` exists but is empty; ready for Day 3+ |

---

## Tech Stack

- **Java 21**
- **Spring Boot 3.5.10**
- **Spring Data JPA** + **Hibernate**
- **Spring Security**
- **PostgreSQL 16**
- **JWT** (jjwt 0.11.5)
- **Swagger/OpenAPI** (springdoc 2.2.0)
- **Lombok**
- **Maven**

---

## Quick Commands

```bash
# Build
./mvnw clean install

# Run
./mvnw spring-boot:run

# App URL
http://localhost:8080

# Demo login (for Day 3)
Username: admin
Password: admin123
```

---

## What’s Next (Day 3)

- JWT authentication endpoints (e.g. `POST /api/auth/login`)
- Security configuration and CORS
- API controllers and DTOs
