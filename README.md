# 🔗 URL Shortener

![Java](https://img.shields.io/badge/Java-21-orange)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.x-brightgreen)
![MySQL](https://img.shields.io/badge/MySQL-8-blue)
![Docker](https://img.shields.io/badge/Docker-enabled-blue)

A secure and production-ready URL Shortener built using **Spring Boot**, **MySQL**, **JWT Authentication**, **Docker**, **Swagger**, and a responsive frontend UI.

---

## ✨ Features

- 🔐 User Registration & Login
- 🔑 JWT Authentication
- 🔗 URL Shortening
- ↪ URL Redirection
- 📊 Click Analytics
- 📋 User Dashboard
- ✅ Validation & Exception Handling
- 📖 Swagger/OpenAPI Documentation
- 🐳 Dockerized Deployment
- 🎨 Responsive Frontend UI

---

## 🛠 Tech Stack

### Backend

- Java 21
- Spring Boot 3
- Spring Security
- JWT
- Spring Data JPA
- Hibernate

### Database

- MySQL 8

### Frontend

- HTML
- CSS
- JavaScript
- Thymeleaf

### DevOps

- Docker
- Docker Compose

### Documentation

- Swagger / OpenAPI

---

## 🏗 Architecture

```text
Controller
    ↓
Service
    ↓
Repository
    ↓
MySQL
```

---

## 📂 Database Design

### User Table

```text
id
name
email
password
createdAt
```

### URL Table

```text
id
longUrl
shortCode
clickCount
createdAt
lastAccessed
expiryDate
userId
```

---

## 🚀 API Endpoints

### Authentication

```http
POST /auth/register
POST /auth/login
```

### URL APIs

```http
POST /api/url/shorten
GET  /api/url/my-urls
GET  /api/url/analytics/{id}
GET  /{shortCode}
```

---

## ▶ Running Locally

### Clone Repository

```bash
git clone https://github.com/mayank2OP/urlshortener.git
```

### Move into Project Directory

```bash
cd urlshortener
```

### Build Project

```bash
mvn clean package
```

### Run Application

```bash
mvn spring-boot:run
```

### Access Application

```text
http://127.0.0.1:8080/login
```

### Swagger UI

```text
http://127.0.0.1:8080/swagger-ui/index.html
```

---

## 🐳 Docker Setup

### Build and Start Containers

```bash
docker compose up --build
```

### Stop Containers

```bash
docker compose down
```

### Application URL

```text
http://127.0.0.1:8080/login
```

---

## 📷 Screenshots

### Login Page

![Login](images/login.png)

### Register Page

![Register](images/register.png)

### Dashboard

![Dashboard](images/dashboard.png)

### Swagger UI

![Swagger](images/swagger.png)

### Docker Containers

![Docker](images/docker.png)

---

## 🚀 Future Enhancements

- ⏰ URL Expiration
- 📝 Custom Alias Support
- 📱 QR Code Generation
- ⚡ Redis Caching
- 🛡 Rate Limiting
- ☁ AWS Deployment

---

## 📁 Project Structure

```text
urlshortener/
│
├── src/
│   ├── main/
│   └── test/
│
├── images/
│   ├── login.png
│   ├── register.png
│   ├── dashboard.png
│   ├── swagger.png
│   └── docker.png
│
├── Dockerfile
├── docker-compose.yml
├── pom.xml
├── README.md
└── .gitignore
```

---

## 👨‍💻 Author

**Mayank Rawat**

- GitHub: https://github.com/mayank2OP
- LinkedIn: https://www.linkedin.com/in/mayank-rawat-540584286

---

## ⭐ Support

If you found this project useful, consider giving it a **⭐ Star** on GitHub.

---

### Built with ❤️ using Spring Boot, MySQL, Docker, and Java 21.