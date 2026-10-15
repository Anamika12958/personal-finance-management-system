# Online Personal Finance Management System

## About the Project

The Online Personal Finance Management System is a Java-based web application designed to help users manage their personal finances. The project aims to provide a platform for tracking income and expenses, managing budgets, and organizing financial information.

## Features

- User registration
- Login page
- Personal finance management
- Income and expense tracking *(planned)*
- Budget management *(planned)*
- Financial reports *(planned)*
- Financial advisor features *(planned)*
- Admin management *(planned)*

## Technologies Used

- **Java** — application logic
- **JSP and HTML** — web pages
- **CSS and JavaScript** — styling and client-side functionality
- **Jakarta Servlets** — handling web requests
- **JDBC** — database connectivity
- **MySQL** — database
- **Apache Tomcat 10.1** — web server
- **Apache Maven** — project build and dependency management
- **Git and GitHub** — version control

## Project Structure

```text
java_project/
├── src/
│   └── main/
│       ├── java/
│       │   └── com/myfinance/
│       │       ├── servlet/
│       │       └── util/
│       └── webapp/
│           ├── index.jsp
│           ├── login.html
│           └── register.html
├── pom.xml
├── .gitignore
└── README.md
```

## Prerequisites

Install the following software:

- JDK
- Apache Maven
- MySQL Server 8.0 or compatible version
- Apache Tomcat 10.1

## Database Setup

1. Start your MySQL server.
2. Create the database:

```sql
CREATE DATABASE personal_finance_db;
```

3. Create the `users` table according to the application's database schema.

## Database Configuration

Configure the following environment variables before running the application:

- `DB_USER` — your MySQL username
- `DB_PASSWORD` — your MySQL password

**Security:** Never commit your actual database password or other secrets to GitHub.

## Build the Project

Open a terminal in the project directory and run:

```bash
mvn clean package
```

The generated WAR file will be located in the `target` directory.

## Run the Application

1. Deploy the generated WAR file to Apache Tomcat 10.1.
2. Start Tomcat.
3. Open your browser and visit:

```text
http://localhost:8080/java_project/
```

The application can also be accessed through its login and registration pages.

## Project Status

This project is currently under development. Additional financial management features and testing will be added as development progresses.

## Future Improvements

- Secure password hashing
- Income and expense dashboards
- Budget tracking and alerts
- Financial reports and visualizations
- Advisor-user interaction
- Admin dashboard and user management

## Author

Developed as an academic project.
