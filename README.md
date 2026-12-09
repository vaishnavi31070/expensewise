# ExpenseWise – Personal Expense Tracker

ExpenseWise is a web-based personal expense management application developed using Java, Spring Boot, Thymeleaf, and MySQL-compatible TiDB Cloud.
It helps users record, organize, track, and analyze their daily expenses through an interactive dashboard. The application also provides monthly budget tracking, category-wise expense summaries, and transaction management.

## 🌐 Live Demo
**Live Application:** https://expensewise-d4yi.onrender.com

## ✨ Features
- **Expense Management:** Add, view, edit, and delete transactions.
- **Dashboard:** View total expenses, transaction count, and average expense.
- **Category-wise Analysis:** Analyze expenses across different categories.
- **Monthly Expense Tracking:** View monthly spending summaries and trends.
- **Budget Management:** Set monthly budgets and monitor remaining balances.
- **Budget Alerts:** Get an overspending warning when expenses exceed the budget.
- **Date Filtering:** Filter transactions based on dates.
- **Search Functionality:** Search transactions by title or category.
- **CSV Import and Export:** Import and export transaction records.
- **Responsive Interface:** Access the application through desktop and mobile browsers.

## 🛠️ Technology Stack

## 🛠️ Technology Stack
**Frontend**
- HTML5
- CSS3
- JavaScript
- Thymeleaf – Server-side template rendering
- Chart.js – Interactive charts and data visualization
**Backend**
- Java 21
- Spring Boot
- Spring MVC – Request handling and routing
- Spring Data JPA – Database access and repository operations
- Hibernate – Object-relational mapping (ORM)
- Bean Validation – Input validation
**Database**
- MySQL 8.0 – Local development database
- TiDB Cloud – Production cloud database
**Build & Dependency Management**
- Apache Maven
**Deployment & Containerization**
- Docker – Application containerization
- Render – Cloud application hosting
**Development & Version Control**
- Eclipse IDE
- MySQL Workbench
- Git
- GitHub

## 🏗️ Application Architecture
The application follows a layered architecture:
1. **Presentation Layer:** Thymeleaf templates display the user interface.
2. **Controller Layer:** Handles HTTP requests and responses.
3. **Service Layer:** Implements application business logic.
4. **Repository Layer:** Performs database operations using Spring Data JPA.
5. **Database Layer:** Stores transaction and budget records.

## 🗄️ Database
ExpenseWise uses a MySQL-compatible relational database.
- Local development: MySQL
- Production deployment: TiDB Cloud
- ORM: Hibernate
- Data access: Spring Data JPA
The database stores transaction details such as ID, title, amount, category, date, and description, along with monthly budget information.

## 🚀 Run Locally
### Prerequisites
- Java 21
- Maven
- MySQL Server
- Eclipse IDE or another Java IDE

### 1. Clone the repository
```bash
git clone https://github.com/vaishnavi31070/expensewise.git
```

### 2. Open the project
Open the cloned `expensewise` folder in Eclipse as an existing Maven project.

### 3. Create the database
Execute the following SQL command in MySQL:
```sql
CREATE DATABASE expensewise;
```

### 4. Configure database connection
The application uses environment variables for database configuration.
For local development, the default settings in `application.properties` use:
- Database URL: `jdbc:mysql://localhost:3306/expensewise`
- Username: `root`
- Password: Your local MySQL password
Configure your local database credentials using environment variables if necessary.

### 5. Run the application
Run the main Spring Boot application class:
`ExpensewiseApplication.java`
Alternatively, use Maven:
```bash
mvn spring-boot:run
```

### 6. Open the application
Visit:
```text
http://localhost:8080
```

## ☁️ Deployment
ExpenseWise is deployed using:
- **Application Hosting:** Render
- **Database Hosting:** TiDB Cloud
- **Containerization:** Docker
- **Source Code:** GitHub
The application uses environment variables for production database configuration. Sensitive credentials are not stored in the source code.

## 📂 Project Structure
```text
expensewise/
│
├── src/
│   ├── main/
│   │   ├── java/com/expensewise/expensewise/
│   │   │   ├── controller/
│   │   │   ├── entity/
│   │   │   ├── repository/
│   │   │   ├── service/
│   │   │   └── ExpensewiseApplication.java
│   │   │
│   │   └── resources/
│   │       ├── static/
│   │       ├── templates/
│   │       └── application.properties
│   │
│   └── test/
│
├── .gitignore
├── Dockerfile
├── mvnw
├── mvnw.cmd
└── pom.xml
```

## 🎯 Project Objectives
- Develop a practical personal expense management system.
- Apply DBMS concepts through relational database integration.
- Implement CRUD operations using Spring Data JPA.
- Generate meaningful expense summaries and reports.
- Understand application deployment using Docker and cloud platforms.

## 👩‍💻 Developer
**Vaishnavi Jadhav**
- GitHub: https://github.com/vaishnavi31070
- LinkedIn: https://linkedin.com/in/vaishnavi-jadhav-b06570352

---

If you find this project useful, feel free to explore the repository!

**ExpenseWise – Track Your Expenses, Manage Your Budget.**
