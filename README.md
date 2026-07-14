# Book My Ticket

A premium, full-stack movie ticket booking application built using **Spring Boot**, **Spring MVC**, **Spring Data JPA**, and **Thymeleaf**.

---

## 🎬 Key Features

### 👤 User Module
*   **OTP-Based Secure Registration:** Email verification using `JavaMailSender` (prints OTP code in development console logs if email credentials are set to mock values).
*   **Real-time Seat Selection:** Interactive seat layout with dynamic color coding based on seat categories (Standard, Premium, VIP) and reservation status.
*   **Mock/Real Payment Gateway:** Integrated with Razorpay. Supports skip-payment test mode when Razorpay API credentials are not active.
*   **QR-Coded Tickets:** Generates high-fidelity QR codes containing booking information for ticket validation.
*   **Booking History:** Access active and past movie reservations with QR tickets.

### ⚙️ Admin Module
*   **Analytics Dashboard:** Visual representation of sales, bookings, movie performance, and register counts.
*   **Movie Management:** Add, edit, and delete movie descriptions, run times, genres, and poster art.
*   **Theatre & Screen Management:** Configure cinema halls, screens, and seat layouts dynamically.
*   **Show Scheduler:** Map show dates, show timings, and ticket prices to specific screens and movies.
*   **User Control:** Block or unblock users securely from the admin panel.

---

## 🛠️ Tech Stack
*   **Language:** Java 17
*   **Framework:** Spring Boot (v3.2.x / v3.4.x)
*   **Security:** Spring Security (InMemory configuration / Role-based authentication)
*   **View Template Engine:** Thymeleaf with Bootstrap 5
*   **Database:** MySQL (relational storage for users, movies, shows, and bookings)
*   **Caching & Session Storage:** In-Memory Redis Mock implementation (handles seat-locking and temporary ticket payloads without external Redis server dependencies)
*   **Object Storage:** Cloudinary (handles image assets for movies and theatres)
*   **Build System:** Maven

---

## 🚀 Setup & Local Execution

### 📋 Prerequisites
1.  **Java JDK 17** or higher installed.
2.  **MySQL Server** running locally.
3.  Ensure a database schema named `book-my-ticket` exists:
    ```sql
    CREATE DATABASE `book-my-ticket`;
    ```

### ⚙️ Configuration
Open [src/main/resources/application.yaml](src/main/resources/application.yaml) and configure your local settings:

*   **Database Settings:** Specify your local MySQL username and password:
    ```yaml
    spring:
      datasource:
        url: jdbc:mysql://localhost:3306/book-my-ticket?useSSL=false&serverTimezone=Asia/Kolkata&allowPublicKeyRetrieval=true
        username: your_mysql_user
        password: your_mysql_password
    ```

*   **Gmail SMTP (Optional):** To send real email notifications, replace the username and app password:
    ```yaml
    spring:
      mail:
        username: your_email@gmail.com
        password: your_gmail_app_password
    ```

*   **Cloudinary URL (Optional):** To use custom poster art, configure your Cloudinary API details:
    ```yaml
    cloudinary:
      url: cloudinary://api_key:api_secret@cloud_name
    ```

### 🏃 Running the Application

1.  **Clean & Package Build:**
    ```bash
    ./mvnw clean package -DskipTests
    ```
2.  **Run the Jar File:**
    ```bash
    java -jar target/book-my-ticket-0.0.1-SNAPSHOT.jar
    ```
3.  **Access the Application:**
    Open [http://localhost:8081](http://localhost:8081) in your browser.

---

## 🔑 Default Credentials

### Admin Login
*   **Email:** `admin@gmail.com`
*   **Password:** `admin`

### Test Registration OTP
During registration, copy the generated OTP code directly from the application's terminal/console logs:
```text
----------------------------------------
DEVELOPMENT MODE OTP: <otp_code>
----------------------------------------
```
