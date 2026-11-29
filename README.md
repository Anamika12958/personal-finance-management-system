# MyFinance — Personal Finance Management System

A full-stack role-based web application built with **Java (Jakarta Servlets, JSP, JDBC)**, **MySQL**, **Maven**, and **Apache Tomcat 10.1**. MyFinance enables individuals to track daily expenses and monthly budgets, collaborate with certified financial advisors, and allows administrators to oversee platform activity.

---

## Features & Role Dashboards

### 1. User Dashboard
* **Self-Registration & Authentication:** Public users can create personalized accounts with BCrypt password hashing.
* **Expense Tracking:** Log daily spending by category, filter by month, and monitor spending breakdowns.
* **Budget Management:** Set monthly category spending limits with real-time progress tracking.
* **Advisor Consultation:** Message financial advisors directly and view personalized financial recommendations.
* **Feedback Submission:** Submit feature requests and platform feedback to administrators.

### 2. Financial Advisor Dashboard
* **Client Overview:** Monitor assigned client activity and financial summaries.
* **Direct Messaging:** Respond to client inquiries and provide tailored guidance.
* **Advice Publishing:** Publish financial recommendations for users.

### 3. Admin Dashboard
* **User Management:** View and manage registered users, advisors, and administrators.
* **Feedback & Ticket Review:** Review and update the status of user-submitted feedback (`PENDING`, `REVIEWED`).
* **System & Security Settings:** Configure application-wide settings such as maintenance mode, self-registration toggles, and password rules.

---

## Tech Stack

* **Backend:** Java, Jakarta Servlets, JSP, JDBC, jBCrypt
* **Frontend:** HTML5, CSS3, JavaScript
* **Database:** MySQL 8.0 (`personal_finance_db`)
* **Build Tool:** Apache Maven
* **Server:** Apache Tomcat 10.1

---

## Demo Login Credentials

| Role | Email | Password |
| :--- | :--- | :--- |
| **Admin** | `admin@gmail.com` | `admin1234` |
| **Financial Advisor** | `advisor@gmail.com` | `advisor12345` |
| **User** | Register via **Create Free Account** | *User-defined* |

---

## Local Setup & Installation

### 1. Clone the Repository
```bash
git clone [https://github.com/](https://github.com/)<your-username>/personal-finance-management-system.git
cd personal-finance-management-system
```

### 2. Configure the MySQL Database
1. Open **MySQL Workbench** and connect to your local MySQL 8.0 server.
2. Open `schema.sql` from the project root and execute the script to create the `personal_finance_db` database, tables, and default accounts.

### 3. Update Database Credentials
Open `src/main/java/com/myfinance/util/DBConnection.java` and verify your local MySQL credentials:
```java
private static final String URL = "jdbc:mysql://localhost:3306/personal_finance_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
private static final String USER = "root";
private static final String PASSWORD = "your_mysql_password";
```

### 4. Build the WAR File with Maven
```bash
mvn clean package
```
This generates `target/java_project.war`.

### 5. Deploy on Apache Tomcat 10.1
1. Copy `target/java_project.war` into your Tomcat `webapps/` directory.
2. Start Apache Tomcat 10.1 (`bin/startup.bat` on Windows or `bin/startup.sh` on Linux/macOS).
3. Open your browser and navigate to:
   ```text
   http://localhost:8080/java_project/
   ```

---

## Project Structure

```text
personal-finance-management-system/
├── src/
│   └── main/
│       ├── java/com/myfinance/   # Servlets, DAOs, Models, Filters, and DB Utilities
│       └── webapp/               # JSP views, HTML pages, CSS, JS, and WEB-INF/web.xml
├── pom.xml                       # Maven dependencies and WAR build configuration
├── schema.sql                    # MySQL database schema and default seeded records
└── README.md                     # Project documentation
```