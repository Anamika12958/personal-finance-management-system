# MyFinance — Personal Finance Management System

A full-stack, role-based personal finance web application built with **Java (Jakarta Servlets, JSP, JDBC)**, **MySQL 8.0**, **Maven**, **Docker**, and **Apache Tomcat 10.1**. MyFinance allows individuals to track daily expenses and monthly budgets, consult with financial advisors, and enables administrators to manage users and platform settings.

## Live Demo

* **Live Application:** [https://personal-finance-management-system.onrender.com](https://personal-finance-management-system.onrender.com)
* **Note:** Hosted on Render's free tier with a managed Aiven MySQL cloud database—the first request after 15 minutes of inactivity may take ~50 seconds while the container wakes up.

---

## Demo Login Credentials

| Role | Email | Password |
| :--- | :--- | :--- |
| **Admin** | `admin@gmail.com` | `admin1234` |
| **Financial Advisor** | `advisor@gmail.com` | `advisor12345` |
| **User** | Register via **Create Free Account** | *User-defined* |

---

## Features & Role Dashboards

### 1. User Dashboard
* **Self-Registration & Authentication:** Public users can register personalized accounts secured with BCrypt password hashing.
* **Expense Tracking:** Log daily transactions by category, filter expenses by month, and monitor spending breakdowns.
* **Budget Management:** Set monthly category spending limits with real-time progress tracking.
* **Advisor Consultation:** Message financial advisors directly and view tailored financial recommendations.
* **Feedback Submission:** Submit feature requests and platform feedback to administrators.

### 2. Financial Advisor Dashboard
* **Client Overview:** Monitor assigned client activity and financial summaries.
* **Direct Messaging:** Respond to client inquiries and provide personalized guidance.
* **Advice Publishing:** Publish financial recommendations for users.

### 3. Admin Dashboard
* **User Management:** View and manage registered users, advisors, and administrators.
* **Feedback & Ticket Review:** Review and update the status of user-submitted feedback (`PENDING`, `REVIEWED`).
* **System & Security Settings:** Configure application-wide controls including maintenance mode, self-registration toggles, and password policies.

---

## Tech Stack & Architecture

* **Backend:** Java 21, Jakarta Servlets, JSP, JDBC, jBCrypt
* **Frontend:** HTML5, CSS3, JavaScript
* **Database:** MySQL 8.0 (Local MySQL / Managed Aiven Cloud MySQL)
* **Build & Containerization:** Apache Maven, Multi-Stage Docker (`maven:3.9-eclipse-temurin-21` & `tomcat:10.1-jdk21-temurin`)
* **Deployment:** Render Web Service (Docker Runtime)

---

## Local Setup & Installation

### 1. Clone the Repository
```bash
git clone [https://github.com/Anamika12958/personal-finance-management-system.git](https://github.com/Anamika12958/personal-finance-management-system.git)
cd personal-finance-management-system
```

### 2. Initialize the MySQL Database
1. Open **MySQL Workbench** and connect to your local MySQL 8.0 instance.
2. Open `schema.sql` from the project root and execute the script to create `personal_finance_db`, all tables, and the default Admin and Advisor accounts.

### 3. Configure Database Credentials
`DBConnection.java` reads `DB_URL`, `DB_USER`, and `DB_PASSWORD` from environment variables in production and falls back to local MySQL settings during development. Update the fallback password in `src/main/java/com/myfinance/util/DBConnection.java` if needed:
```java
private static final String URL = System.getenv("DB_URL") != null
        ? System.getenv("DB_URL")
        : "jdbc:mysql://localhost:3306/personal_finance_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
private static final String USER = System.getenv("DB_USER") != null
        ? System.getenv("DB_USER")
        : "root";
private static final String PASSWORD = System.getenv("DB_PASSWORD") != null
        ? System.getenv("DB_PASSWORD")
        : "your_local_mysql_password";
```

### 4. Build & Run Locally on Apache Tomcat 10.1
```bash
mvn clean package
```
Copy `target/java_project.war` into your Tomcat `webapps/` folder, start Tomcat, and open `http://localhost:8080/java_project/`.

---

## Cloud Deployment (Docker + Render + Aiven)

1. **Database:** Import `schema.sql` into a cloud MySQL 8.0 instance (e.g., Aiven).
2. **Container Build:** The root `Dockerfile` compiles the Maven WAR package and deploys it as `ROOT.war` on Apache Tomcat 10.1.
3. **Environment Variables:** Configure the following variables on your hosting platform:
   * `DB_URL` — JDBC connection string for your cloud MySQL instance (`sslMode=REQUIRED`)
   * `DB_USER` — Cloud database username
   * `DB_PASSWORD` — Cloud database password
   * `PORT` — `8080`

---

## Project Structure

```text
personal-finance-management-system/
├── src/
│   └── main/
│       ├── java/com/myfinance/   # Servlets, DAOs, Models, Filters, and DBConnection
│       └── webapp/               # JSP views, HTML pages, CSS, JS, and WEB-INF/web.xml
├── Dockerfile                    # Multi-stage Maven + Tomcat 10.1 production image
├── pom.xml                       # Maven dependencies and WAR build configuration
├── schema.sql                    # MySQL database schema and seeded default records
└── README.md                     # Project documentation
```