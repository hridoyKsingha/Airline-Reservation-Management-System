# Airline Reservation Management System

### A Java-Based Desktop Application for Airline Flight Booking and Reservation Management

<p align="center">
  <img src="https://img.shields.io/badge/Java-21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white" alt="Java 21"/>
  <img src="https://img.shields.io/badge/Java%20Swing-GUI-4479A1?style=for-the-badge" alt="Java Swing"/>
  <img src="https://img.shields.io/badge/MySQL-8.0-4479A1?style=for-the-badge&logo=mysql&logoColor=white" alt="MySQL"/>
  <img src="https://img.shields.io/badge/Apache%20Maven-Build-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white" alt="Maven"/>
  <img src="https://img.shields.io/badge/JDBC-Database%20Connectivity-007396?style=for-the-badge" alt="JDBC"/>
  <img src="https://img.shields.io/badge/Git-Version%20Control-F05032?style=for-the-badge&logo=git&logoColor=white" alt="Git"/>
  <img src="https://img.shields.io/badge/GitHub-Repository-181717?style=for-the-badge&logo=github&logoColor=white" alt="GitHub"/>
</p>

---

## Table of Contents

1. [Project Overview](#1-project-overview)
2. [Project Objectives](#2-project-objectives)
3. [Project Scope](#3-project-scope)
4. [Key Features](#4-key-features)
5. [System Workflow](#5-system-workflow)
6. [Technology Stack](#6-technology-stack)
7. [Software Architecture](#7-software-architecture)
8. [Object-Oriented Programming Concepts](#8-object-oriented-programming-concepts)
9. [Database Design](#9-database-design)
10. [Project Structure](#10-project-structure)
11. [Installation and Setup](#11-installation-and-setup)
12. [Application Screenshots](#12-application-screenshots)
13. [Security Considerations](#13-security-considerations)
14. [Limitations](#14-limitations)
15. [Future Enhancements](#15-future-enhancements)
16. [Academic Information](#16-academic-information)
17. [Project Team](#17-project-team)
18. [Conclusion](#18-conclusion)

---

## 1. Project Overview

The **Airline Reservation Management System** is a Java-based desktop application designed to simplify and organize essential airline reservation and flight management operations.

The system provides a graphical interface through which administrators can manage flight information, monitor reservations, and access passenger details. Customers can register, log in, search for available flights, select seats, book tickets, make simulated payments, and access their electronic tickets.

The application integrates Java Swing for its graphical user interface and MySQL for persistent data storage. JDBC is used to establish communication between the application and the database.

The project demonstrates the practical implementation of Object-Oriented Programming principles, database management, layered application architecture, and desktop software development.

## 2. Project Objectives

The primary objectives of this project are:

- To develop a functional airline reservation management application using Java.
- To apply Object-Oriented Programming concepts in a real-world-inspired software project.
- To implement role-based authentication for administrators and customers.
- To provide an organized system for managing flights and reservations.
- To maintain flight, seat, passenger, booking, and payment information.
- To simplify the process of flight searching and ticket booking.
- To develop a user-friendly graphical interface using Java Swing.
- To establish reliable database connectivity using JDBC and MySQL.
- To improve code organization through separation of application responsibilities.

## 3. Project Scope

The application focuses on the fundamental operations of an airline reservation system.

### Administrator Operations

Administrators are responsible for managing flight information and monitoring reservation activities.

### Customer Operations

Customers can access flight information, reserve seats, manage their bookings, and view electronic tickets.

### Database Operations

The system stores and retrieves relevant information related to users, flights, seats, bookings, and payments through a MySQL relational database.

## 4. Key Features

### 4.1 Administrator Module

The administrator module provides management functionality for the airline reservation system.

**Features include:**

- Administrator login and authentication.
- Add new flight information.
- Update existing flight details.
- Manage flight records.
- View passenger booking information.
- Access booking and payment records.
- Filter booking information by flight.
- View final passenger lists for eligible confirmed and successfully paid bookings.
- Refresh administrative information.

### 4.2 Customer Module

The customer module provides the primary reservation functionality.

**Features include:**

- Customer registration and login.
- Search for available flights.
- View flight schedules and destinations.
- View ticket prices.
- Browse seat availability.
- Select available seats.
- Complete flight booking operations.
- Access personal booking history.
- Cancel eligible bookings.
- View electronic tickets.
- Print tickets.

### 4.3 Flight Management

The flight management functionality allows administrators to maintain flight-related information.

Flight records include information such as:

- Flight number.
- Origin.
- Destination.
- Departure date and time.
- Arrival information, where configured.
- Ticket price.
- Seat capacity.
- Flight status.

### 4.4 Seat Management

The seat management module provides seat selection and availability information.

- Displays available and booked seats.
- Allows customers to select an available seat.
- Associates selected seats with bookings.
- Updates seat availability after booking.
- Releases seats when eligible bookings are cancelled.

### 4.5 Booking Management

The booking module manages customer reservation records.

- Creates booking records.
- Associates customers with flights and seats.
- Maintains booking status.
- Displays booking history.
- Supports eligible booking cancellations.

### 4.6 Payment Management

The application includes simulated payment functionality.

Supported demonstration payment methods include:

- bKash
- Nagad
- Visa
- MasterCard

The system records relevant payment information and displays payment status.

**Important:** Payment operations are simulated for academic demonstration purposes. The application does not connect to real banking services or process actual financial transactions.

### 4.7 Electronic Ticket Management

The ticket module provides electronic ticket information after booking.

Ticket information includes:

- Passenger details.
- Flight number.
- Flight information.
- Seat number.
- Booking information.
- Payment status.
- QR code and barcode generation support.

Customers can view and print their electronic tickets.

## 5. System Workflow

The general application workflow is described below.

### Administrator Workflow

1. The administrator opens the application.
2. The administrator logs in using authorized credentials.
3. The administrator accesses the dashboard.
4. Flight information can be added or updated.
5. Booking and payment information can be reviewed.
6. Eligible passenger information can be accessed through the final passenger list.

### Customer Workflow

1. The customer opens the application.
2. The customer registers or logs in.
3. The customer accesses the customer dashboard.
4. Available flights can be searched and reviewed.
5. The customer selects an available seat.
6. A booking is created.
7. The customer completes the simulated payment process.
8. The customer can access booking history and the electronic ticket.

### Booking Lifecycle

```text
Customer Authentication
          |
          v
     Flight Search
          |
          v
     Flight Selection
          |
          v
      Seat Selection
          |
          v
     Booking Creation
          |
          v
   Simulated Payment
          |
          v
   Booking Confirmation
          |
          v
  Electronic Ticket Access
```

## 6. Technology Stack

The project uses the following technologies and development tools.

| Technology | Version / Type | Purpose |
|---|---|---|
| Java | JDK 21 | Core application development |
| Java Swing | Java GUI Toolkit | Desktop user interface |
| MySQL | 8.0 | Relational database |
| JDBC | Java Database Connectivity | Database communication |
| Apache Maven | 3.x | Build automation and dependency management |
| BCrypt | Password hashing library | Password protection |
| ZXing | QR and barcode library | Ticket code generation |
| Git | Version control | Source code management |
| GitHub | Repository hosting | Project collaboration and storage |
| Visual Studio Code | IDE | Development environment |

### Technology References

- [Java](https://www.oracle.com/java/)
- [MySQL](https://www.mysql.com/)
- [Apache Maven](https://maven.apache.org/)
- [Git](https://git-scm.com/)
- [GitHub](https://github.com/)
- [ZXing](https://github.com/zxing/zxing)

## 7. Software Architecture

The application follows a layered software architecture to separate different responsibilities and improve maintainability.

### 7.1 Model Layer

The Model layer represents the primary data entities used throughout the application.

Examples include:

- User
- Flight
- Booking
- Seat
- Payment

### 7.2 DAO Layer

The Data Access Object (DAO) layer handles database-related operations.

Its responsibilities include:

- Inserting records.
- Retrieving records.
- Updating information.
- Deleting or modifying records where supported.
- Executing database queries.

### 7.3 Service Layer

The Service layer contains application-level business logic.

It connects the user interface with the data access layer and manages operations such as authentication, booking, and flight-related processing.

### 7.4 User Interface Layer

The UI layer provides graphical interaction through Java Swing.

It contains the login screen, administrator dashboard, customer dashboard, booking interfaces, and ticket display components.

## 8. Object-Oriented Programming Concepts

This project applies important Object-Oriented Programming concepts through its classes, objects, and application structure.

| OOP Concept | Application |
|---|---|
| Encapsulation | Organizing data and related operations within classes |
| Abstraction | Separating application logic from database operations |
| Inheritance | Using Java class inheritance where appropriate |
| Polymorphism | Supporting flexible behavior through method overriding and interfaces where implemented |
| Classes and Objects | Representing users, flights, bookings, seats, and payments |

The project also demonstrates modular programming, code reuse, and separation of responsibilities.

## 9. Database Design

The application uses a MySQL relational database named:

`airline_reservation`

The main database tables are:

| Table Name | Description |
|---|---|
| `users` | Stores customer and administrator information |
| `flights` | Stores flight details and schedules |
| `seats` | Stores seat information and availability |
| `bookings` | Stores passenger reservation records |
| `payments` | Stores payment-related records |

### Database Relationships

The database structure connects users, flights, seats, bookings, and payments.

Conceptually:

- A user can have multiple booking records.
- A flight can have multiple seats.
- A booking is associated with a customer, flight, and selected seat.
- A booking can have associated payment information.

These relationships help maintain structured reservation records and reduce unnecessary data duplication.

## 10. Project Structure

The project follows a Maven-based directory structure.

```text
Airline-Reservation-Management-System/
│
├── src/
│   └── main/
│       ├── java/
│       │   └── com/airline/
│       │       ├── dao/
│       │       │
│       │       ├── model/
│       │       │
│       │       ├── service/
│       │       │
│       │       ├── ui/
│       │       │
│       │       └── Main.java
│       │
│       └── resources/
│           └── db.properties
│
├── pom.xml
├── .gitignore
└── README.md
```

**Directory descriptions:**

- `dao/` — Database access and query operations.
- `model/` — Application data models.
- `service/` — Business logic and application services.
- `ui/` — Java Swing graphical interfaces.
- `resources/` — Local application configuration.
- `pom.xml` — Maven project configuration and dependencies.
- `.gitignore` — Specifies files excluded from version control.

## 11. Installation and Setup

Follow the instructions below to configure and run the application locally.

### 11.1 Prerequisites

Install the following software:

- Java Development Kit (JDK) 21 or later.
- Apache Maven.
- MySQL Server 8.0 or a compatible version.
- MySQL Workbench.
- Visual Studio Code or IntelliJ IDEA.
- Git.

### 11.2 Clone the Repository

Open a terminal and execute:

```bash
git clone https://github.com/hridoyKsingha/Airline-Reservation-Management-System.git
```

### 11.3 Navigate to the Project Directory

```bash
cd Airline-Reservation-Management-System
```

### 11.4 Configure MySQL Database

Start MySQL Server and open MySQL Workbench.

Create the database:

```sql
CREATE DATABASE airline_reservation;
```

Configure the local database connection using the project's `db.properties` configuration file.

Provide the appropriate:

- Database URL.
- MySQL username.
- MySQL password.

Ensure the required database tables and relationships are configured before starting the application.

**Security Notice:** The `db.properties` file contains private database configuration information. It should remain local and must not be uploaded to a public GitHub repository.

### 11.5 Build the Project

Run the following command:

```bash
mvn clean package
```

Maven will resolve the required dependencies and build the application.

### 11.6 Run the Application

Execute:

```bash
mvn exec:java -Dexec.mainClass="com.airline.Main"
```

The application should launch through its Java Swing graphical interface when the environment and database configuration are correctly prepared.

## 12. Application Screenshots

This section presents the graphical interfaces of the application.

Add actual screenshots captured from the running application in the `screenshots` directory.

### 12.1 Login Interface

![Login Interface](screenshots/login.png)

### 12.2 Administrator Dashboard

![Administrator Dashboard](screenshots/admin-dashboard.png)

### 12.3 Customer Dashboard

![Customer Dashboard](screenshots/customer-dashboard.png)

### 12.4 Flight Search and Booking

![Flight Booking Interface](screenshots/flight-booking.png)

### 12.5 Seat Selection

![Seat Selection Interface](screenshots/seat-selection.png)

### 12.6 Electronic Ticket

![Electronic Ticket](screenshots/electronic-ticket.png)

## 13. Security Considerations

Security is an important consideration in application development.

The project includes the following security-related practices:

- Password hashing using BCrypt.
- Separate administrator and customer access.
- Input validation during authentication and registration.
- Database access through JDBC.
- Private database configuration excluded from version control.

Database credentials should always be maintained outside publicly accessible source code.

## 14. Project Limitations

The current implementation is designed primarily for academic demonstration.

The following limitations should be considered:

- Payment operations are simulated and do not involve real financial transactions.
- The application is a Java Swing desktop application rather than a publicly hosted web application.
- Email notifications and external airline service integrations are not included.
- Some operational features may require additional development for production-level deployment.

## 15. Future Enhancements

The system can be further improved through the following developments:

1. Integration with secure online payment gateways.
2. Automated email and booking notifications.
3. Advanced flight filtering and search functionality.
4. Enhanced administrative reporting and analytics.
5. Improved passenger management and reservation controls.
6. Real-time integration with airline information services.
7. Development of a web-based version.
8. Cloud-based deployment and centralized database hosting.

## 16. Academic Information

| Field | Information |
|---|---|
| University | Metropolitan University, Sylhet |
| Course Name | Object Oriented Programming Lab |
| Course Code | CSE-222 |
| Project Title | Airline Reservation Management System |
| Project Category | Academic Group Project |
| Programming Language | Java |
| Database | MySQL |

## 17. Project Team

| Name | Student ID |
|---|---|
| Hridoy Kumar Singha | 232-115-318 |
| Sunjida Siddiqua | 232-115-255 |

## 18. Conclusion

The Airline Reservation Management System represents the practical application of Java programming, Object-Oriented Programming principles, graphical user interface development, and relational database management.

The project provides an organized environment for managing flight information, customer reservations, seat availability, payment records, and electronic tickets.

Through the development process, practical experience was gained in Java Swing, JDBC, MySQL, Maven, application architecture, database integration, and collaborative software development using Git and GitHub.

The project serves as an academic demonstration of how fundamental software engineering concepts can be applied to develop a structured desktop-based reservation management solution.

---

## Project Repository

**GitHub Repository:**  
https://github.com/hridoyKsingha/Airline-Reservation-Management-System

**University:** Metropolitan University, Sylhet

**Course:** Object Oriented Programming Lab (CSE-222)

---

<p align="center">
  <strong>Airline Reservation Management System</strong><br/>
  Academic Group Project<br/>
  Metropolitan University, Sylhet
</p>
