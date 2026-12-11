# Airline Reservation Management System

**A Java-Based Desktop Application for Airline Booking and Reservation Management**

---

## 1. Project Overview

The Airline Reservation Management System is a desktop-based application developed using Java and MySQL to manage essential airline reservation activities.

The application provides separate interfaces for administrators and customers. Administrators can manage flight information and monitor passenger bookings, while customers can search for flights, select seats, make simulated payments, and access their electronic tickets.

The primary goal of this project is to demonstrate the practical application of Object-Oriented Programming concepts, database connectivity, and graphical user interface development.

## 2. Project Objectives

- Develop a structured airline reservation management application.
- Implement secure user authentication and role-based access.
- Simplify flight management and ticket booking operations.
- Maintain accurate passenger, flight, seat, and payment records.
- Provide an intuitive graphical user interface.
- Apply Object-Oriented Programming principles in a practical project.

## 3. System Features

### 3.1 Administrator Module

- Administrator authentication.
- Add and update flight information.
- Manage flight records.
- View booking and payment information.
- Access final passenger lists.
- Monitor reservation details.

### 3.2 Customer Module

- Customer registration and login.
- Search and view available flights.
- View flight schedules and ticket prices.
- Select available seats.
- Book flight tickets.
- View booking history.
- Cancel eligible bookings.
- Access and print electronic tickets.

### 3.3 Ticket and Payment Management

- Electronic ticket generation.
- Passenger and flight information display.
- Booking and seat information.
- QR code and barcode generation support.
- Simulated payment methods, including bKash, Nagad, Visa, and MasterCard.

**Note:** Payment functionality is implemented for academic demonstration purposes and does not process real financial transactions.

## 4. Technology Stack

| Technology | Application |
|---|---|
| Java 21 | Core application development |
| Java Swing | Graphical user interface |
| MySQL 8.0 | Relational database management |
| JDBC | Database connectivity |
| Apache Maven | Project build and dependency management |
| BCrypt | Password hashing |
| ZXing | QR code and barcode generation |
| Git and GitHub | Version control and project hosting |

## 5. Database Structure

The application uses a MySQL relational database with the following primary tables:

| Table | Description |
|---|---|
| `users` | Stores administrator and customer information |
| `flights` | Stores flight details and schedules |
| `seats` | Maintains seat information and availability |
| `bookings` | Stores passenger reservation records |
| `payments` | Maintains payment transaction records |

## 6. Application Architecture

The project follows a layered structure to separate application responsibilities.

- **Model Layer:** Represents application entities and data structures.
- **DAO Layer:** Handles database operations and data access.
- **Service Layer:** Contains application logic and business rules.
- **UI Layer:** Provides graphical interfaces and user interaction.

This structure improves code organization, readability, and maintainability.

## 7. Project Structure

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

## 8. Installation and Execution

### Prerequisites

Ensure that the following software is installed:

- JDK 21 or later
- Apache Maven
- MySQL Server 8.0 or compatible
- MySQL Workbench
- Visual Studio Code or IntelliJ IDEA

### Step 1: Clone the Repository

```bash
git clone https://github.com/hridoyKsingha/Airline-Reservation-Management-System.git
```

### Step 2: Navigate to the Project Directory

```bash
cd Airline-Reservation-Management-System
```

### Step 3: Configure the Database

Start MySQL Server and create the project database:

```sql
CREATE DATABASE airline_reservation;
```

Configure the local database connection properties in `db.properties` with the appropriate MySQL connection details.

Ensure that the required database tables are created before running the application.

**Important:** Database credentials and other sensitive configuration details must remain private and must not be committed to the public repository.

### Step 4: Build the Application

```bash
mvn clean package
```

### Step 5: Run the Application

```bash
mvn exec:java -Dexec.mainClass="com.airline.Main"
```

## 9. Security Considerations

- Password hashing using BCrypt.
- Separate administrator and customer access.
- Input validation during authentication and registration.
- Database credentials excluded from version control.
- Database operations handled through JDBC.

## 10. Academic Information

| Field | Information |
|---|---|
| University | Metropolitan University, Sylhet |
| Course Name | Object Oriented Programming Lab |
| Course Code | CSE-222 |
| Project Title | Airline Reservation Management System |
| Project Type | Academic Group Project |

## 11. Project Team

| Name | Student ID |
|---|---|
| Hridoy Kumar Singha | 232-115-318 |
| Sunjida Siddiqua | 232-115-255 |

## 12. Future Enhancements

The system can be extended with the following improvements:

- Integration with a real payment gateway.
- Automated email notifications and booking confirmations.
- Advanced flight search and filtering.
- Comprehensive administrative reports and analytics.
- Development of a web-based version of the application.

## 13. Conclusion

The Airline Reservation Management System demonstrates how Java-based desktop application development and relational database management can be combined to implement an organized airline reservation solution.

Through this project, practical experience was gained in Object-Oriented Programming, Java Swing, JDBC, MySQL, software architecture, and collaborative development using Git and GitHub.

---

**Developed as an academic project for the Object Oriented Programming Lab (CSE-222).**

**Metropolitan University, Sylhet**

