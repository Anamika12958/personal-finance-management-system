# Online Personal Finance Management System

## About the Project

The Online Personal Finance Management System is a Java-based web application designed to help users manage their personal finances. It aims to provide a platform for tracking income and expenses, managing budgets, and organizing financial information.

This project is being developed as an academic project using Java web technologies and MySQL.

## Features

- User registration
- Login page
- Personal finance management
- Income and expense tracking *(planned)*
- Budget management *(planned)*
- Financial reports *(planned)*
- Financial advisor features *(planned)*
- Admin dashboard and user management *(planned)*

## Technologies Used

- **Java (JDK 26 or compatible version)** — application logic
- **JSP and HTML** — web pages
- **CSS and JavaScript** — styling and client-side functionality
- **Jakarta Servlets** — handling web requests
- **JDBC** — database connectivity
- **MySQL 8.0** — database
- **Apache Tomcat 10.1** — web server
- **Apache Maven** — build and dependency management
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

- JDK compatible with the project configuration
- Apache Maven 3.10 or compatible version
- MySQL Server 8.0 or compatible version
- Apache Tomcat 10.1

Verify Java and Maven installation:

```bash
java -version
mvn -version
```

## Database Setup

1. Start your MySQL server.
2. Open MySQL Workbench or the MySQL command-line client.
3. Create the project database:

```sql
CREATE DATABASE personal_finance_db;
```

4. Create the `users` table according to the application's database schema.

## Database Configuration

The application reads database credentials from environment variables.

Configure these variables before running the application:

- `DB_USER` — your MySQL username
- `DB_PASSWORD` — your MySQL password

On Windows PowerShell, for example:

```powershell
$env:DB_USER = "your_mysql_username"
$env:DB_PASSWORD = "your_mysql_password"
```

Replace the example values with your own credentials. These commands apply to the current PowerShell session.

**Security:** Never commit real database credentials, passwords, or other secrets to GitHub. Use a dedicated database account with only the permissions the application needs.

## Build the Project

Open a terminal in the directory containing `pom.xml` and run:

```bash
mvn clean package
```

After a successful build, the WAR file will be generated at:

```text
target/java_project.war
```

## Run the Application

1. Build the project using Maven.
2. Deploy `target/java_project.war` to the `webapps` directory of Apache Tomcat 10.1.
3. Configure the database credentials in the environment available to Tomcat.
4. Start or restart Tomcat.
5. Open the application in your browser:

```text
http://localhost:8080/java_project/
```

The login and registration pages can be accessed through their respective application URLs.

## Project Status

This project is currently under development. The application includes initial web pages and database connectivity code. Additional financial management features, security improvements, and testing are planned.

## Future Improvements

- Secure password hashing
- Income and expense tracking dashboard
- Budget tracking and alerts
- Financial reports and visualizations
- Financial advisor-user interaction
- Admin dashboard and user management
- Improved validation and error handling

## Author

Developed as an academic project.
