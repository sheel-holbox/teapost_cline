# ☕ TeaPost — E-commerce Tea Store

A full-stack e-commerce application for a premium tea store called **TeaPost**.

---

## 🧩 Project Structure

```
cline/
├── hello_world.py              # Python Hello World (3x)
├── tea-post-backend/            # Java / Spring Boot REST API
│   ├── pom.xml
│   └── src/main/java/com/teapost/
│       ├── TeaPostApplication.java
│       ├── controller/          # REST controllers
│       ├── model/               # JPA entities (Product, User, Order)
│       ├── repository/          # Spring Data repositories
│       └── service/             # Business logic layer
└── tea-post-frontend/           # HTML / CSS / JS frontend
    ├── index.html
    ├── css/style.css
    └── js/app.js
```

---

## 🚀 Running Locally

### 1. Backend (Spring Boot)

```bash
cd tea-post-backend
mvn spring-boot:run
```

Starts on **http://localhost:8080**

| Endpoint | Description |
|----------|-------------|
| `GET /api/health` | Health check |
| `GET /api/products` | List all active products |
| `POST /api/products` | Create a product |
| `POST /api/users/register` | Register a user |
| `POST /api/orders` | Place an order |
| `GET /api/orders/user/{id}` | Orders by user |

### 2. Frontend (Static)

```bash
cd tea-post-frontend
python3 -m http.server 3000
```

Open **http://localhost:3000** in a browser.

---

## 🛠 Tech Stack

| Layer | Technology |
|-------|-----------|
| Backend | Java 17+, Spring Boot 3.2, Spring Data JPA, H2 (dev DB) |
| Frontend | Vanilla HTML5, CSS3, JavaScript |
| Build | Maven |

## 📄 License

MIT

---

## 🤖 Generation Info

| Attribute | Value |
|-----------|-------|
| **Model** | DeepSeek V4 Flash (medium) |
| **Token Count** | 35,614 |
| **Cost** | $0.03 |

