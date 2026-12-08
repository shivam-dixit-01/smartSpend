# SmartSpend – AI Powered Personal Finance Manager

**SmartSpend** is a full-stack BCA final-year mini project for tracking personal income and expenses, visualizing spending patterns, and generating AI-assisted financial insights.

## Features
- **Authentication & Security:** User registration and sign-in with BCrypt password hashing (`jbcrypt`), server-side `HttpSession` management (`AuthFilter` + `no-store` cache headers), and per-session CSRF token protection (`CsrfUtil`) on all state-changing forms.
- **Income & Expense Management:** Add, view, edit, and delete income and expense records in MySQL (`PreparedStatement` + strict `user_id` ownership checks).
- **Transaction History & Filtering:** Combined history with keyword search, category filter, type filter (`INCOME` / `EXPENSE`), and inclusive date-range filtering.
- **Dashboard & Analytics:** `BigDecimal` financial totals (`Total Balance`, `Total Income`, `Total Expenses`, `Savings`), period presets (`Last 6 Months`, `This Month`, `Last Month`, `All Time`, `Custom Range`), previous-month spending comparison, and responsive Chart.js visualizations (`Monthly Overview` & `Expense Breakdown`).
- **AI Smart Insights (Google Gemini):** Server-side integration calling Gemini `generateContent` (`gemini-2.5-flash` default) using only aggregated financial totals, with XSS-safe rendering (`textContent`) and graceful fallback when `GEMINI_API_KEY` is not set.

## Technology Stack
- **Frontend:** HTML5, CSS3 (custom properties, responsive desktop/mobile layout), Vanilla JavaScript, Chart.js (CDN)
- **Backend:** Java 17 target bytecode (JDK 26.0.2.1), Jakarta Servlet 6.0 / JSP 3.1 / JSTL 3.0 (`jakarta.servlet.*`), Gson 2.11.0, jBCrypt 0.4
- **Database:** MySQL 8.x + JDBC (`mysql-connector-j` 8.4.0)
- **Server & Build:** Apache Tomcat 10.1.62, Apache Maven 3.10.2 (WAR packaging)
- **AI:** Google Gemini API (REST `v1beta` `generateContent`)

## Software Requirements
- Java JDK 17+ (verified with JDK 26.0.2.1, `--release 17`)
- Apache Maven 3.9+ (verified with 3.10.2)
- Apache Tomcat 10.1.x (verified with 10.1.62)
- MySQL Server 8.x (verified with 8.0.40)

## 1. Database Setup (MySQL)
Run `database/schema.sql` to create the `smartspend` database and tables (`users`, `transactions`):
```powershell
cd "c:\Users\91904\OneDrive\Desktop\smart spend"
mysql -u root -p < database\schema.sql
```

## 2. Configure Private MySQL Credentials
Copy `src/main/resources/db.properties.example` to `src/main/resources/db.properties` (excluded by `.gitignore`) and enter your local MySQL credentials:
```properties
db.url=jdbc:mysql://localhost:3306/smartspend?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
db.user=YOUR_MYSQL_USER
db.password=YOUR_MYSQL_PASSWORD
```
Test connectivity:
```powershell
java -cp "src\main\resources;target\SmartSpend\WEB-INF\classes;target\SmartSpend\WEB-INF\lib\*" com.smartspend.util.DBConnectionTest
```

## 3. Configure Gemini API Key (Optional for AI Insights)
Set `GEMINI_API_KEY` in the server environment before starting Tomcat (never put keys in JavaScript, JSP, or source files):
```powershell
$env:GEMINI_API_KEY = "your_gemini_api_key_here"
# Optional model override:
# $env:GEMINI_MODEL = "gemini-2.5-flash"
```
If `GEMINI_API_KEY` is omitted, SmartSpend shows a clear fallback notice in the **Smart Insights** card while all other features continue working normally.

## 4. Build & Deploy to Apache Tomcat 10.1
```powershell
cd "c:\Users\91904\OneDrive\Desktop\smart spend"
mvn clean package
Copy-Item -Force "target\SmartSpend.war" "<TOMCAT_HOME>\webapps\SmartSpend.war"
```
Set `JAVA_HOME` and start Tomcat:
```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-26.0.2.1"
<TOMCAT_HOME>\bin\startup.bat
```
Open in Chrome:
- **`http://localhost:8080/SmartSpend/`**

## 5. Testing Instructions
See [TESTING_REPORT.md](file:///c:/Users/91904/OneDrive/Desktop/smart%20spend/TESTING_REPORT.md) for the complete test matrix and verification results.
1. Register a new account at `/register.jsp` and sign in at `/login.jsp`.
2. Add income (`/income`) and expenses (`/expenses`), then edit/delete/filter at `/transactions`.
3. Switch reporting periods on `/dashboard` and verify summary cards and Chart.js charts update.
4. Click **Generate Insights** in the **Smart Insights** card (with or without `GEMINI_API_KEY` configured).
