# Online Personal Finance Management System (MyFinance)

A full-stack Java web application built with **Jakarta Servlets (Tomcat 10.1)**, **JDBC + DAO**, **MySQL 8.0**, **Apache Maven**, and **HTML5/CSS3/Vanilla JS + Chart.js**.

## Features

- **Role-Based Access Control**: Strict session and route enforcement (`AuthFilter`) for `ADMIN`, `ADVISOR`, and `USER` roles, with BCrypt password hashing (`PasswordService`).
- **User Portal (`/user/dashboard.html`)**:
  - Monthly expense tracker (add, edit, delete) and category breakdown doughnut chart.
  - Budget overview with color-coded progress bars (budgeted, spent, remaining) and budget vs. spent bar chart.
  - Personalized financial advice inbox, direct advisor messaging, platform feedback submission, and profile/password management.
- **Financial Advisor Portal (`/advisor/dashboard.html`)**:
  - Inspect client spending and budget progress by month.
  - Publish and manage financial advice for clients.
  - Direct client messaging and interaction statistics.
- **Admin Portal (`/admin/dashboard.html`)**:
  - User management (create, update role/active status, delete).
  - Security settings and system configuration management.
  - Platform-wide analytics charts and user feedback ticket triage.

## Prerequisites

- **JDK 21+**
- **Apache Maven 3.9+**
- **MySQL Server 8.0+** & **MySQL Workbench**
- **Apache Tomcat 10.1**
- **VS Code** (with *Extension Pack for Java* and *Community Server Connectors* or *Tomcat for Java*)

## 1. Database Setup (MySQL Workbench)

1. Start your MySQL Server.
2. Open **MySQL Workbench** and connect to your local instance.
3. Open [schema.sql](schema.sql) (`File -> Open SQL Script...`).
4. Execute the entire script (`Ctrl+Shift+Enter`). This creates `personal_finance_db`, all 8 tables (`users`, `expenses`, `budgets`, `advice`, `messages`, `security_settings`, `system_settings`, `feedback`), and sample seed data.

> **Note**: Sample seed accounts (`admin@myfinance.com`, `advisor@myfinance.com`, `user@myfinance.com`) are included in `schema.sql`. You can also register a new `USER` account from `register.html` (which hashes passwords with BCrypt) and promote roles via MySQL or the Admin dashboard.

## 2. Configure Database Credentials

Set the following environment variables so `DBConnection.java` and Tomcat 10.1 can connect to MySQL:

On Windows PowerShell:

```powershell
$env:DB_USER = "your_mysql_username"
$env:DB_PASSWORD = "your_mysql_password"
```

For persistent configuration in VS Code / Tomcat 10.1:
- Add `DB_USER` and `DB_PASSWORD` to your Windows User Environment Variables (or to Tomcat's `bin/setenv.bat`: `set "DB_USER=root"` and `set "DB_PASSWORD=your_password"`).

## 3. Build the WAR Package with Maven

Run from the project root:

```powershell
mvn clean package
```

(If running in a sandboxed environment with a local cache: `mvn clean package "-Dmaven.repo.local=.m2"`.)

This produces:

```text
target/java_project.war
```

## 4. Deploy and Run on Apache Tomcat 10.1 in VS Code

1. In VS Code, install **Community Server Connectors** (or **Tomcat for Java**) from the Extensions Marketplace.
2. Open the **SERVERS** view in the Explorer sidebar, click **Create New Server**, and select your **Apache Tomcat 10.1** installation directory.
3. Ensure `DB_USER` and `DB_PASSWORD` are available in Tomcat's environment.
4. Right-click the Tomcat 10.1 server -> **Add Deployment** -> select `target/java_project.war`.
5. Start the Tomcat server and open your browser at:

```text
http://localhost:8080/java_project/
```

- Landing page: `http://localhost:8080/java_project/index.html`
- Login page: `http://localhost:8080/java_project/login.html`
- Registration page: `http://localhost:8080/java_project/register.html`
