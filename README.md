# 📚 LibraryHub – Library Management System

A full-stack library management web application built with **Spring Boot**, **Spring Security**, **MySQL** and **Thymeleaf**.
Admins manage books, members and borrowing. Students search the catalogue, reserve books and track their own borrowing and fines.

> **Live demo:**  https://library-management-system-xot8.onrender.com
## ✨ Features

### 🔐 Authentication and roles
- Separate **Admin** and **Student** login with Spring Security
- Passwords stored with **BCrypt** encryption
- Role-based access: students are blocked from admin pages (Access Denied)
- A student login is created automatically when an admin adds a member

### 👨‍💼 Admin
- Book management: add, edit, delete, with category
- Member management
- **Issue and return books** with automatic due date (14 days)
- **Automatic fine calculation** (Rs.5 per day after the due date)
- **Borrow limit**: maximum 3 books per member
- **Dashboard** with live statistics, charts (Chart.js) and recent activity
- Reports: overdue books, fines collected, active reservations

### 🎓 Student
- **Smart search** by title, author and category together, with availability filter
- **Pagination** on book lists
- **Book reservation** with a queue; a reserved book is held for the first member in the queue
- **My Account**: own borrowing history, books in hand, fine due, reservations
- **Recommendations** based on borrowing history (same category, same author, popularity)

## 🛠️ Tech stack

| Layer | Technology |
|---|---|
| Backend | Java 21, Spring Boot 3.2, Spring Data JPA (Hibernate) |
| Security | Spring Security, BCrypt |
| Database | MySQL |
| Frontend | Thymeleaf, Bootstrap 5, Chart.js |
| Build | Maven |

## 🚀 Run locally

**Requirements:** Java 21, MySQL running locally

1. Clone the repository
   ```bash
   git clone https://github.com/srisowbarniga/library-management-system.git
   cd library-management-system
   ```
2. Set the database environment variables (PowerShell example)
   ```powershell
   $env:SPRING_DATASOURCE_URL="jdbc:mysql://localhost:3306/librarydb?createDatabaseIfNotExist=true"
   $env:SPRING_DATASOURCE_USERNAME="root"
   $env:SPRING_DATASOURCE_PASSWORD="your_mysql_password"
   ```
3. Start the application
   ```powershell
   ./mvnw spring-boot:run
   ```
4. Open http://localhost:8080

On first start the app creates the tables and adds **sample books, members and borrowing records**, plus an admin account and a student account for every member.

## 👤 Default accounts (local demo only)

| Role | Username | Password |
|---|---|---|
| Admin | `admin` | `admin123` |
| Student | `arun.kumar` | `student123` |

Change these passwords before any public deployment.

## 🗂️ Project structure

```
src/main/java/com/library/management
├── config        # Spring Security, demo data and user seeding
├── controller    # Web controllers (books, members, issue/return, reservations, dashboard)
├── dto           # View models for tables and cards
├── entity        # JPA entities (Book, Member, IssueBook, Reservation, AppUser)
├── repository    # Spring Data JPA repositories
└── service       # Business logic (issue/return, fines, search, recommendations, dashboard)
```

## 🔮 Future improvements
- REST APIs with Swagger documentation
- Email reminders for due dates
- Barcode / ISBN scanning

## 👩‍💻 Author

**Sri Sowbarniga**, pre-final year ECE student, aspiring backend developer (Java and Spring Boot).
