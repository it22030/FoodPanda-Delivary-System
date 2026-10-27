# 🍔 FoodPanda Delivery System

A full-stack **real-time food delivery and ride-sharing platform** built with **Spring Boot**, **WebSocket (STOMP)**, and vanilla **HTML/CSS/JavaScript**.

---

## 🚀 Live Demo Pages

| Page | URL | Description |
|------|-----|-------------|
| 🏠 Home | `http://localhost:8080` | Landing / index page |
| 👤 User Client | `http://localhost:8080/order-user-client.html` | Customer-facing app |
| 🛠️ Admin Dashboard | `http://localhost:8080/order.html` | Admin panel (password: `admin123`) |
| 🏍️ Rider App | `http://localhost:8080/rider.html` | Rider mobile interface |

---

## ✨ Features

### 👤 User / Customer
- 🔐 Auto-login & manual login (phone number based)
- 🍕 Browse food menu with categories & search
- 🛒 Add to cart, update quantities, remove items
- 📦 Real-time order placement & tracking
- 📊 Live order status timeline: `Confirmed → Preparing → Ready → On the way → Delivered`
- 🏍️ View assigned rider info (name & phone)
- 📜 Order history (Active & Past orders)
- ⭐ Rate food & rider after delivery
- 🚗 Ride sharing request & real-time status
- 💬 Live chat with admin support
- 🔔 Real-time toast notifications for every status update
- 📱 Mobile-responsive design

### 🛠️ Admin Dashboard
- 🔐 Password-protected login (`admin123`)
- 📊 Dashboard with live stats (orders, revenue, riders, users)
- 📋 Order management with status update buttons
- 🍽️ Product (Food Item) management — Add / Edit / Delete
- 🏍️ Rider management — Add / Edit / Status update
- ✅ Rider registration approval system
- 📁 Category management
- 👥 Customer overview
- 📈 Analytics with charts (Chart.js)
- 💬 Live chat with customers
- 🔔 Real-time notifications for new orders

### 🏍️ Rider App
- 👤 Register & await admin approval
- 🟢 Go online / offline (availability toggle)
- 📬 Receive new order notifications
- ✅ Accept / Reject delivery requests
- 📦 Update delivery status
- 💬 Chat with admin

---

## 🛠️ Tech Stack

| Layer | Technology |
|-------|-----------|
| Backend | Spring Boot 2.7.0 |
| Real-time | WebSocket + STOMP protocol |
| Database | H2 In-Memory (auto-configured) |
| ORM | Spring Data JPA + Hibernate |
| Boilerplate | Lombok |
| Frontend | HTML5, CSS3, Vanilla JavaScript |
| UI Framework | Bootstrap 5.3 |
| Icons | Font Awesome 6 |
| Charts | Chart.js |
| Build Tool | Maven |
| Java Version | Java 17 (recommended) |

---

## 📁 Project Structure

```
FoodPanda-Delivery-System/
├── src/
│   └── main/
│       ├── java/com/javatechie/
│       │   ├── RealtimeNotificationApplication.java   # Main entry point
│       │   ├── config/
│       │   │   └── WebSocketConfig.java               # STOMP WebSocket config
│       │   ├── controller/
│       │   │   ├── WebSocketController.java           # WS message handlers + REST APIs
│       │   │   └── OrderController.java               # Additional REST endpoints
│       │   ├── model/
│       │   │   ├── Order.java
│       │   │   ├── Product.java
│       │   │   ├── Rider.java
│       │   │   ├── User.java
│       │   │   └── ChatMessage.java
│       │   └── repository/
│       │       ├── OrderRepository.java
│       │       ├── ProductRepository.java
│       │       ├── RiderRepository.java
│       │       ├── UserRepository.java
│       │       └── ChatMessageRepository.java
│       └── resources/
│           ├── application.properties
│           └── static/
│               ├── index.html                         # Landing page
│               ├── order-user-client.html             # User/Customer app
│               ├── order.html                         # Admin dashboard
│               └── rider.html                         # Rider app
├── pom.xml
└── README.md
```

---

## ⚙️ Prerequisites

- ✅ **Java 17** (JDK) — [Download](https://adoptium.net/)
- ✅ **Maven 3.6+** — [Download](https://maven.apache.org/download.cgi)
- ✅ **Git** — [Download](https://git-scm.com/)

---

## 🚀 How to Run

### Step 1 — Clone the repo
```bash
git clone https://github.com/it22030/FoodPanda-Delivary-System.git
cd FoodPanda-Delivary-System
```

### Step 2 — Run with Maven (Windows PowerShell)
```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-17"
$env:Path = "C:\Program Files\Java\jdk-17\bin;" + $env:Path
mvn spring-boot:run
```

### Step 3 — Open in browser
```
http://localhost:8080
```

### Alternative — Build & run JAR
```bash
mvn clean package -DskipTests
java -jar target/food-delivery-system-1.0.0.jar
```

---

## 🔑 Login Credentials

| Role | Page | Credential |
|------|------|-----------|
| 👤 User | `order-user-client.html` | Auto-login (Demo User) or enter phone number |
| 🛠️ Admin | `order.html` | Password: **`admin123`** |
| 🏍️ Rider | `rider.html` | Register with name, phone, vehicle |

---

## 📡 WebSocket Topics

| Topic | Purpose |
|-------|---------|
| `/topic/order` | Order status updates (broadcast to all) |
| `/topic/products` | Menu/product updates from admin |
| `/topic/chat` | Live chat messages |
| `/topic/rider/status` | Rider availability updates |
| `/topic/rider/notifications` | New order alerts to riders |
| `/topic/rider/{id}` | Assignment notification to specific rider |

---

## 📡 REST API Endpoints

| Method | URL | Description |
|--------|-----|-------------|
| GET | `/api/products` | All products |
| GET | `/api/products/active` | Active products only |
| GET | `/api/orders` | All orders |
| GET | `/api/orders/user/{userId}` | Orders by user ID |
| GET | `/api/riders` | All riders |
| GET | `/api/riders/available` | Available riders |
| GET | `/api/stats` | Dashboard statistics |
| GET | `/api/health` | Health check |

---

## 🗄️ Database (H2 In-Memory)

No setup required! Auto-configured H2 database.

- **H2 Console:** `http://localhost:8080/h2-console`
- **JDBC URL:** `jdbc:h2:mem:testdb`
- **Username:** `sa` | **Password:** *(empty)*

> ⚠️ Data resets every application restart.

---

## 🔄 Real-time Order Flow

```
👤 User places order
      ↓  /app/order/status  (WebSocket)
🖥️  Backend saves → broadcasts → /topic/order
      ↓
🛠️  Admin receives → updates status (Preparing → Ready)
      ↓  /app/admin/order/update
🖥️  Backend saves → broadcasts → /topic/order
      ↓
👤 User gets real-time notification 🔔
      ↓
🛠️  Admin assigns Rider → /topic/rider/{riderId}
      ↓
🏍️  Rider accepts → "On the way" → "Delivered"
      ↓
👤 User sees delivery confirmation 🎉
```

---

## 🤝 Contributing

1. Fork the repository
2. Create your branch: `git checkout -b feature/my-feature`
3. Commit changes: `git commit -m 'Add my feature'`
4. Push: `git push origin feature/my-feature`
5. Open a Pull Request

---

## 📄 License

This project is open-source under the [MIT License](LICENSE).

---

## 👨‍💻 Author

**it22030** — [GitHub](https://github.com/it22030)

> Built with ❤️ using Spring Boot + WebSocket for real-time food delivery management