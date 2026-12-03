# 🎓 Internship Management System (IMS)

A full-stack Spring Boot web application connecting students with internship opportunities and employers who post them, overseen by an admin.

---

## 🏗️ Tech Stack

| Layer       | Technology                                     |
|-------------|------------------------------------------------|
| Backend     | Spring Boot 3.2, Spring MVC                    |
| Database    | MySQL 8 + Spring Data JPA (Hibernate)          |
| Security    | Spring Security 6, BCrypt, Role-based access   |
| Frontend    | Thymeleaf, HTML5, CSS3, JavaScript ES6         |
| Email       | Spring Boot Mail (JavaMailSender / Gmail SMTP) |
| Charts      | Chart.js                                       |
| Icons       | Font Awesome 6                                 |

---

## 📁 Project Structure

```
src/
├── main/
│   ├── java/com/internship/ims/
│   │   ├── InternshipManagementSystemApplication.java
│   │   ├── config/
│   │   │   ├── AsyncConfig.java
│   │   │   ├── CustomAuthSuccessHandler.java
│   │   │   ├── DataInitializer.java
│   │   │   └── SecurityConfig.java
│   │   ├── controller/
│   │   │   ├── AdminController.java
│   │   │   ├── AuthController.java
│   │   │   ├── EmployerController.java
│   │   │   ├── ResumeController.java
│   │   │   ├── RootController.java
│   │   │   └── StudentController.java
│   │   ├── dto/
│   │   │   ├── JobSearchDto.java
│   │   │   └── RegistrationDto.java
│   │   ├── entity/
│   │   │   ├── Application.java
│   │   │   ├── Bookmark.java
│   │   │   ├── Job.java
│   │   │   ├── Notification.java
│   │   │   ├── Resume.java
│   │   │   └── User.java
│   │   ├── exception/
│   │   │   ├── GlobalExceptionHandler.java
│   │   │   └── UserAlreadyExistsException.java
│   │   ├── repository/
│   │   │   ├── ApplicationRepository.java
│   │   │   ├── BookmarkRepository.java
│   │   │   ├── JobRepository.java
│   │   │   ├── NotificationRepository.java
│   │   │   ├── ResumeRepository.java
│   │   │   └── UserRepository.java
│   │   └── service/
│   │       ├── ApplicationService.java
│   │       ├── BookmarkService.java
│   │       ├── CustomUserDetailsService.java
│   │       ├── EmailService.java
│   │       ├── JobService.java
│   │       ├── NotificationService.java
│   │       ├── ResumeService.java
│   │       └── UserService.java
│   └── resources/
│       ├── application.properties
│       ├── static/
│       │   ├── css/style.css
│       │   └── js/main.js
│       └── templates/
│           ├── admin/
│           │   ├── dashboard.html
│           │   ├── jobs.html
│           │   └── users.html
│           ├── auth/
│           │   ├── login.html
│           │   └── register.html
│           ├── employer/
│           │   ├── applicants.html
│           │   ├── dashboard.html
│           │   ├── job-edit.html
│           │   ├── job-form.html
│           │   ├── jobs.html
│           │   └── profile.html
│           ├── error/
│           │   ├── 403.html
│           │   └── general.html
│           └── student/
│               ├── applications.html
│               ├── bookmarks.html
│               ├── dashboard.html
│               ├── job-detail.html
│               ├── jobs.html
│               ├── notifications.html
│               └── profile.html
```

---

## ⚙️ Setup Instructions

### 1. Prerequisites

- Java 17+
- Maven 3.6+
- MySQL 8.0+
- IDE: IntelliJ IDEA / VS Code / Eclipse

### 2. MySQL Database Setup

**MySQL Workbench Connection:**
- **Host:** localhost
- **Port:** 3306
- **Username:** your MySQL username
- **Password:** your MySQL password
- **Database:** internship_db (auto-created by app)

**Or via command line:**
```bash
mysql -h localhost -u your-mysql-username -p
```

**Verify connection:**
```sql
SHOW DATABASES;
USE internship_db;
SHOW TABLES;
```

> The app will automatically create the database and tables on first run via Hibernate (`spring.jpa.hibernate.ddl-auto=update`)

### 3. Configure application.properties

Set your database credentials in the environment before starting the application. In PowerShell:

```powershell
$env:DB_USERNAME = "your-mysql-username"
$env:DB_PASSWORD = "your-mysql-password"
```

On macOS or Linux:

```bash
export DB_USERNAME="your-mysql-username"
export DB_PASSWORD="your-mysql-password"
```

Email is optional. To enable email notifications, set these properties locally in `application.properties` or provide the corresponding Spring `MAIL_USERNAME` and `MAIL_PASSWORD` environment variables:

```properties
# Update these with your Gmail credentials for email notifications
spring.mail.username=your-email@gmail.com
spring.mail.password=your-gmail-app-password
```

> **Gmail App Password:** Go to Google Account → Security → 2-Step Verification → App Passwords → Generate one for "Mail"

> **Email is optional for running the app.** If you skip email config, the app still works — email sending will just log an error silently.

### 4. Run the Application

**Via Maven:**
```bash
cd internship-management-system
mvn spring-boot:run
```

**Via IDE:**
- Import as Maven project
- Run `InternshipManagementSystemApplication.java`

**Via JAR:**
```bash
mvn clean package -DskipTests
java -jar target/ims-1.0.0.jar
```

### 5. Access the Application

Open your browser and go to: **http://localhost:8080**

---

## 🔐 Default Login Credentials

| Role     | Email                      | Password     |
|----------|----------------------------|--------------|
| Admin    | admin@ims.com              | admin123     |
| Employer | employer@techcorp.com      | employer123  |
| Student  | student@example.com        | student123   |

---

## 📊 Sample Data (Auto-Created on First Run)

The `DataInitializer` automatically creates:

**Users:**
- 1 Admin account
- 1 Employer (TechCorp Solutions)
- 1 Student (Arjun Sharma)

**Internships (3 sample postings):**
- Java Backend Developer Intern – ₹15,000/month – Bangalore – Onsite
- React Frontend Developer Intern – ₹12,000/month – Remote
- Data Science Intern – ₹18,000/month – Hyderabad – Hybrid

---

## 🎯 Features

### Student
- Register, login with BCrypt password security
- Browse & search internships with filters (keyword, location, type, stipend, skills, duration)
- Apply with optional cover letter
- Track application status (Applied / Shortlisted / Under Review / Rejected)
- Upload/replace resume (PDF, DOC, DOCX)
- Bookmark/save internships
- In-app notification bell with unread count
- Dashboard with Chart.js doughnut chart analytics
- Download own resume

### Employer
- Register and manage company profile
- Post, edit, delete internship listings
- View all applicants per job
- View applicant's resume and portfolio link
- Update application status (triggers email + in-app notification)
- Dashboard with applicant analytics

### Admin
- View platform analytics (users, jobs, applications)
- Manage all students and employers (activate/deactivate)
- View and remove any job posting
- Chart.js bar chart overview
- Search/filter users and jobs

---

## 🔒 Security

- BCrypt password hashing (strength 10)
- Role-based URL access via Spring Security
- CSRF protection (default Spring Security)
- Custom login failure/success handlers
- Deactivated accounts cannot log in

---

## 📧 Email Notifications

Triggered automatically on:
1. **User Registration** → Welcome email
2. **Application Submitted** → Confirmation to student
3. **Status Changed to Shortlisted** → Congratulations email to student
4. **Status Changed to Rejected** → Notification email to student

All emails are sent asynchronously (non-blocking).

---

## 🗃️ Database Schema

```
users          → id, name, email, password, role, active, portfolio_link, phone, company_name, company_website, created_at
jobs           → id, title, description, skills, stipend, duration, location, type, active, posted_at, employer_id
applications   → id, student_id, job_id, status, applied_date, cover_letter
resumes        → id, user_id, file_path, file_name, uploaded_at
notifications  → id, user_id, message, status, created_at
bookmarks      → id, student_id, job_id, saved_at
```

---

## ❓ Troubleshooting

| Issue | Fix |
|-------|-----|
| `Access denied` for MySQL | Update username/password in application.properties |
| Email fails | Use Gmail App Password, not account password |
| Port 8080 in use | Add `server.port=8081` to application.properties |
| `Table not found` | Change `ddl-auto=update` to `ddl-auto=create` on first run |
| `ClassNotFoundException` | Run `mvn clean install` |
