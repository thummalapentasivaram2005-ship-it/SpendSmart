# SpendSmart – Personal Finance and Expense Tracker

SpendSmart is a Java-based personal finance management web application developed using Spring Boot and MySQL. It helps users track income and expenses, manage monthly budgets, analyze spending patterns, and generate financial reports.

## Features

- **User Authentication:** Secure registration and login using Spring Security and password encryption.
- **Dashboard:** View total income, expenses, balance, and recent transactions.
- **Transaction Management:** Add, edit, delete, search, and filter income and expense transactions.
- **Budget Management:** Create monthly category-wise budgets and monitor spending progress.
- **Financial Reports:** Generate monthly financial summaries and downloadable PDF reports.
- **Smart Spending Insights:** View savings percentage, expense comparisons, and spending suggestions.
- **Data Visualization:** Analyze monthly spending trends and category-wise expenses using charts.
- **CSV Export:** Export transaction records.
- **Profile Management:** Update email and change account password.
- **Password Recovery:** Reset forgotten passwords through email verification.

## Technologies Used

| Category | Technologies |
|---|---|
| Programming Language | Java 21 |
| Backend | Spring Boot |
| Frontend | HTML, CSS, JavaScript, Thymeleaf |
| Database | MySQL |
| ORM | Spring Data JPA, Hibernate |
| Security | Spring Security, BCrypt |
| Charts | Chart.js |
| PDF Generation | OpenPDF |
| Build Tool | Maven |
| Version Control | Git and GitHub |
| IDE | Visual Studio Code |

## Project Structure

```text
SpendSmart/
├── src/
│   ├── main/
│   │   ├── java/com/spendsmart/
│   │   │   ├── config/
│   │   │   ├── controller/
│   │   │   ├── entity/
│   │   │   ├── repository/
│   │   │   └── service/
│   │   └── resources/
│   │       ├── templates/
│   │       ├── static/
│   │       └── application.properties.example
│   └── test/
├── pom.xml
├── mvnw
├── mvnw.cmd
└── README.md
```

## Prerequisites

Install the following before running the application:

- Java Development Kit (JDK) 21
- MySQL Server
- Git

## Installation and Setup

### 1. Clone the repository

```bash
git clone https://github.com/thummalapentasivaram2005-ship-it/SpendSmart.git
```

### 2. Open the project directory

```bash
cd SpendSmart
```

### 3. Create the MySQL database

Open MySQL and execute:

```sql
CREATE DATABASE spendsmart;
```

### 4. Configure application properties

Copy `src/main/resources/application.properties.example` to a new file named `application.properties` in the same folder.

Update your database username and password using environment variables:

```text
DB_USERNAME=your_mysql_username
DB_PASSWORD=your_mysql_password
```

For email-based password recovery, configure:

```text
MAIL_USERNAME=your_gmail_address
MAIL_PASSWORD=your_gmail_app_password
```

Never upload your actual passwords or private configuration to GitHub.

### 5. Run the application

On Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

Alternatively, if Maven is installed:

```bash
mvn spring-boot:run
```

### 6. Open the application

Visit:

```text
http://localhost:8080
```

Register an account and start managing your personal finances.

## Security

- Passwords are encrypted using BCrypt.
- Spring Security handles authentication.
- User transactions are associated with individual accounts.
- Password reset tokens have an expiration period.
- Sensitive configuration is excluded from version control.

## Future Enhancements

- Interactive financial analytics.
- Enhanced savings recommendations.
- Mobile-responsive user experience.
- Additional financial visualization features.

## Developer

**Thummalapenta Venkata Sivaram**

GitHub: [thummalapentasivaram2005-ship-it](https://github.com/thummalapentasivaram2005-ship-it)

## License

This project is available for educational and portfolio purposes.
