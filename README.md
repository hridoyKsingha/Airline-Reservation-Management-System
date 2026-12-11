# ✈️ Airline Reservation Management System

<p align="center">
  <strong>A Java-Based Desktop Application for Airline Booking and Reservation Management</strong>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Java-21-orange?style=for-the-badge&logo=openjdk" />
  <img src="https://img.shields.io/badge/Java%20Swing-GUI-blue?style=for-the-badge" />
  <img src="https://img.shields.io/badge/MySQL-8.0-blue?style=for-the-badge&logo=mysql" />
  <img src="https://img.shields.io/badge/Maven-Build-red?style=for-the-badge&logo=apachemaven" />
</p>

---

## 📌 Project Overview

The **Airline Reservation Management System** is a Java-based desktop application developed to simplify airline flight reservation and management operations.

The system provides separate Admin and Customer functionalities, allowing administrators to manage flights and reservations while customers can search flights, select seats, make simulated payments, and access their electronic tickets.

The application uses Java Swing for its graphical user interface and MySQL for database management.

## 🎯 Project Objectives

- Automate basic airline reservation operations.
- Provide a user-friendly desktop interface.
- Manage flight schedules and seat availability.
- Simplify customer booking and cancellation.
- Maintain booking and payment records.
- Generate electronic tickets for passengers.

## ✨ Key Features

### 👨‍💼 Admin Panel
- Admin authentication.
- Add and update flight information.
- Manage flight records.
- View booking and payment information.
- View final passenger lists.

### 👤 Customer Panel
- Customer registration and login.
- Search available flights.
- View flight details and ticket prices.
- Select available seats.
- Book flight tickets.
- Simulated payment options.
- View booking history.
- Cancel eligible bookings.
- View and print electronic tickets.

### 🎫 Ticket Management
- Electronic ticket generation.
- Passenger and flight information.
- Seat and booking details.
- QR code and barcode generation support.

## 🛠️ Technology Stack

| Technology | Purpose |
|---|---|
| Java 21 | Core programming language |
| Java Swing | Graphical User Interface |
| MySQL 8.0 | Database management |
| JDBC | Database connectivity |
| Maven | Dependency and build management |
| BCrypt | Password hashing |
| ZXing | QR code and barcode generation |
| Git & GitHub | Version control |

## 🗄️ Database Design

The application uses MySQL with the following main tables:

- `users` — Customer and administrator information.
- `flights` — Flight details and schedules.
- `seats` — Seat availability and assignment.
- `bookings` — Passenger booking records.
- `payments` — Payment transaction records.

## ⚙️ Installation and Setup

### Prerequisites

Make sure you have installed:

- JDK 21 or later
- Apache Maven
- MySQL Server 8.0 or compatible
- Visual Studio Code or IntelliJ IDEA

### 1. Clone the Repository

```bash
git clone https://github.com/hridoyKsingha/Airline-Reservation-Management-System.git
```

### 2. Open the Project

```bash
cd Airline-Reservation-Management-System
```

### 3. Configure the Database

1. Start MySQL Server.
2. Open MySQL Workbench.
3. Create the database:

```sql
CREATE DATABASE airline_reservation;
```

4. Configure your database connection in the project's local `db.properties` file.

**Important:** Never upload database passwords or private credentials to GitHub.

### 4. Build the Project

```bash
mvn clean package
```

### 5. Run the Application

```bash
mvn exec:java -Dexec.mainClass="com.airline.Main"
```

## 📁 Project Structure

```text
Airline-Reservation-Management-System/
│
├── src/
│   └── main/
│       ├── java/
│       │   └── com/airline/
│       │       ├── dao/
│       │       ├── model/
│       │       ├── service/
│       │       ├── ui/
│       │       └── Main.java
│       │
│       └── resources/
│           └── db.properties
│
├── pom.xml
├── .gitignore
└── README.md
```

## 🔐 Security

- Password hashing using BCrypt.
- Role-based access for Admin and Customer.
- Database access through JDBC.
- Sensitive database configuration excluded from version control.

## 💳 Payment Information

The project includes simulated payment methods such as:

- bKash
- Nagad
- Visa
- MasterCard

**Note:** Payment functionality is developed for academic demonstration purposes. It does not process real financial transactions.

## 🎓 Academic Information

| Field | Details |
|---|---|
| University | Metropolitan University, Sylhet |
| Course Name | Object Oriented Programming Lab |
| Course Code | CSE-222 |
| Project Type | Academic Group Project |

## 👥 Project Team

| Name | Student ID |
|---|---|
| Hridoy Kumar Singha | 22222 |
| HKS | 3333 |

## 🚀 Future Improvements

- Online payment gateway integration.
- Email booking confirmation.
- Advanced flight search and filtering.
- Enhanced reporting and analytics.
- Deployment of a web-based version.

## 👨‍💻 Contributors

**Hridoy Kumar Singha**

- GitHub: [@hridoyKsingha](https://github.com/hridoyKsingha)
- LinkedIn: [Hridoy Kumar Singha](https://www.linkedin.com/in/hridoy-kumar-singha/)
- Facebook: [Hridoy Kumar Singha](https://www.facebook.com/hridoyKsingha)

---

<p align="center">
  <strong>Developed with ❤️ using Java, Swing and MySQL</strong>
</p>

<p align="center">
  © 2026 Airline Reservation Management System
</p>
