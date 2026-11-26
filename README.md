# 🎓 LearnPulse — Enterprise Online Learning Platform (REST API)

[![Java 21](https://img.shields.io/badge/Java-21%20LTS-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)](https://www.oracle.com/java/)
[![Spring Boot 3.3.5](https://img.shields.io/badge/Spring_Boot-3.3.5-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![Spring Security](https://img.shields.io/badge/Spring_Security-6.x-6DB33F?style=for-the-badge&logo=springsecurity&logoColor=white)](https://spring.io/projects/spring-security)
[![Microsoft SQL Server](https://img.shields.io/badge/Database-Microsoft_SQL_Server-CC292B?style=for-the-badge&logo=microsoftsqlserver&logoColor=white)](https://www.microsoft.com/en-us/sql-server)
[![Swagger UI](https://img.shields.io/badge/OpenAPI-Swagger_UI_3-85EA2D?style=for-the-badge&logo=swagger&logoColor=black)](http://localhost:8080/swagger-ui.html)
[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg?style=for-the-badge)](LICENSE)

A production-grade, modular **Online Learning Platform Backend** architected using **Spring Boot 3**, **Spring Security (Stateless JWT)**, **Spring Data JPA / Hibernate**, and **Microsoft SQL Server**.

Designed for scalable course delivery, role-based authorization, dynamic completion tracking, auto-evaluated knowledge assessments, and gamified achievement badges.

---

## 📑 Table of Contents
- [Key Features](#-key-features)
- [System Architecture](#-system-architecture)
- [Role-Based Access Control (RBAC)](#-role-based-access-control-rbac)
- [Dynamic Milestone Progress Engine](#-dynamic-milestone-progress-engine)
- [Automatically Graded Assessments](#-automatically-graded-assessments)
- [Database Schema (Microsoft SQL Server)](#-database-schema-microsoft-sql-server)
- [Pre-Seeded Demo Accounts](#-pre-seeded-demo-accounts)
- [API Reference](#-api-reference)
- [Postman Testing Guide](#-postman-testing-guide)
- [Local Setup & Execution](#-local-setup--execution)

---

## 🌟 Key Features

- **Role-Based Access Control (RBAC)**: Fine-grained permissions separating **Students**, **Instructors**, and **Administrators** via method-level security (`@PreAuthorize`).
- **Course & Lesson Curriculum**: Sequential lesson delivery supporting video streaming embeds (YouTube, Vimeo, MP4) and rich markdown technical documentation.
- **Real-Time Progress Tracking**: Dynamic percentage calculation per course enrollment (e.g., $4 / 10 = 40\%$).
- **Auto-Graded Quizzes**: Instant assessment scoring, automated question grading, passing threshold validation, and answer explanations.
- **Gamification & Milestone Badges**: Automated badge awards upon completing first lessons, reaching 50% milestone, course graduation, and acing quizzes (100%).
- **Instructor & Admin Portals**: Enrolled student tracking tables, platform-wide analytics (enrollments, completions, rates), and user governance.
- **Interactive OpenAPI/Swagger 3**: Live API exploration and testing at `/swagger-ui.html`.

---

## 🏗️ System Architecture

```mermaid
flowchart TD
    Client["Postman / Web Client"]
    
    subgraph Spring_Security["Spring Security 6 (Stateless JWT)"]
        AuthFilter["AuthTokenFilter"]
        JwtUtil["JwtUtils (HMAC-SHA256)"]
        UserDetailSvc["UserDetailsServiceImpl"]
    end

    subgraph Controllers["REST Controller Layer"]
        AuthController["AuthController (/api/auth)"]
        CourseController["CourseController (/api/courses)"]
        EnrollmentController["EnrollmentController (/api/enrollments)"]
        ProgressController["ProgressController (/api/progress)"]
        QuizController["QuizController (/api/quizzes)"]
        BadgeController["BadgeController (/api/badges)"]
        InstructorController["InstructorController (/api/instructor)"]
        AdminController["AdminController (/api/admin)"]
    end

    subgraph Service_Layer["Business Service Layer"]
        CourseSvc["CourseService"]
        EnrollSvc["EnrollmentService"]
        ProgressSvc["ProgressService (Dynamic % Engine)"]
        QuizSvc["QuizService (Auto-Grader)"]
        BadgeSvc["BadgeService (Gamification)"]
        AdminSvc["AdminService"]
    end

    subgraph Persistence["Spring Data JPA & Hibernate"]
        Repos["JPA Repositories (9 Interfaces)"]
    end

    subgraph Database["Database"]
        MSSQL[("Microsoft SQL Server\nDatabase: learning_platform")]
    end

    Client -->|Bearer JWT| AuthFilter
    AuthFilter --> JwtUtil
    AuthFilter --> UserDetailSvc
    AuthFilter --> Controllers
    Controllers --> Service_Layer
    Service_Layer --> Repos
    Repos --> MSSQL
```

---

## 🛡️ Role-Based Access Control (RBAC)

| Capability | Student (`ROLE_STUDENT`) | Instructor (`ROLE_INSTRUCTOR`) | Administrator (`ROLE_ADMIN`) |
| :--- | :---: | :---: | :---: |
| Browse Published Courses | ✅ | ✅ | ✅ |
| Enroll / Drop Courses | ✅ | ❌ | ❌ |
| Access Lessons & Reading Material | ✅ | ✅ | ✅ |
| Mark Lessons Complete & Advance % | ✅ | ❌ | ❌ |
| Take & Submit Assessments | ✅ | ❌ | ❌ |
| Earn Achievement Badges | ✅ | ❌ | ❌ |
| Author & Manage Courses | ❌ | ✅ | ✅ |
| Add & Organize Lessons | ❌ | ✅ | ✅ |
| Track Enrolled Student Progress | ❌ | ✅ (Own courses) | ✅ (All courses) |
| Platform Analytics & KPIs | ❌ | ❌ | ✅ |
| User Role Governance | ❌ | ❌ | ✅ |

---

## 📈 Dynamic Milestone Progress Engine

The platform satisfies the core mathematical specification:
> *"A student enrolls in a Java course containing ten lessons. After completing four lessons, the application displays 40% course completion."*

$$\text{Progress Percentage} = \min\left(100, \left\lfloor \frac{\text{Completed Lessons}}{\text{Total Course Lessons}} \times 100 \right\rfloor \right)$$

### Milestone Progression Example:
1. **0 Lessons Complete**: $\frac{0}{10} \times 100 = \mathbf{0\%}$
2. **4 Lessons Complete**: $\frac{4}{10} \times 100 = \mathbf{40\%}$ *(Pre-seeded state for Alex Mercer)*
3. **5 Lessons Complete**: $\frac{5}{10} \times 100 = \mathbf{50\%}$ $\rightarrow$ Automatically unlocks the *"Steady Pacer"* badge (`HALF_WAY`)
4. **10 Lessons Complete**: $\frac{10}{10} \times 100 = \mathbf{100\%}$ $\rightarrow$ Sets `completed = true`, timestamps `completed_at`, and awards *"Course Graduate"* badge (`COURSE_COMPLETED`)

---

## 📝 Automatically Graded Assessments

Quizzes support multiple-choice questions with configurable passing scores (default 75%):
- **Submission Payload**: Student provides a key-value mapping of `{ questionId: selectedOptionId }`.
- **Auto-Grading Algorithm**: Compares against `is_correct = 1` options in $O(N)$ time.
- **Evaluation Payload**: Returns raw score, percentage, passing verdict (`passed: true/false`), comprehensive explanations, and unlocks the *"Quiz Ace"* badge on 100% scores.

---

## 🗄️ Database Schema (Microsoft SQL Server)

The application automatically manages 11 interconnected relational tables:

```
learning_platform (Microsoft SQL Server)
├── users                  (id, name, email, password, role, bio, avatar_url, created_at)
├── courses                (id, title, description, category, level, thumbnail_url, published, instructor_id, created_at, updated_at)
├── lessons                (id, course_id, title, description, content_type, video_url, content, duration_minutes, order_index, is_free_preview)
├── enrollments            (id, student_id, course_id, enrolled_at, last_accessed_at, progress_percentage, completed, completed_at)
├── lesson_progress        (id, student_id, lesson_id, course_id, completed, completed_at)
├── quizzes                (id, course_id, title, description, passing_score, created_at)
├── quiz_questions         (id, quiz_id, question_text, order_index, explanation)
├── quiz_options           (id, question_id, option_text, is_correct)
├── quiz_submissions       (id, student_id, quiz_id, score, correct_answers, total_questions, passed, submitted_at)
├── badges                 (id, code, title, description, icon_name)
└── user_badges            (id, user_id, badge_id, awarded_at)
```

---

## 🔑 Pre-Seeded Demo Accounts

Every fresh start automatically populates seed entities so you can begin testing instantly:

| Persona | Name | Email | Password | Role & Pre-configured Scenario |
| :--- | :--- | :--- | :--- | :--- |
| **Student** | Alex Mercer | `student@demo.com` | `password123` | `ROLE_STUDENT` • Enrolled in Java 21 Masterclass with **4/10 lessons (40%)** |
| **Instructor** | Prof. Sarah Connor | `instructor@demo.com` | `password123` | `ROLE_INSTRUCTOR` • Author of Java 21 Masterclass (10 lessons) |
| **Admin** | Platform Admin | `admin@demo.com` | `password123` | `ROLE_ADMIN` • System oversight & user role promotion |

---

## 📡 API Reference

### Authentication (`/api/auth`)
| Method | Endpoint | Access | Description |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/auth/register` | Public | Register new student or instructor |
| `POST` | `/api/auth/login` | Public | Authenticate user and receive Bearer JWT |
| `GET` | `/api/auth/me` | Authenticated | Fetch authenticated user profile |

### Courses & Lessons (`/api/courses`)
| Method | Endpoint | Access | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/courses` | Public | List all published courses with metadata |
| `GET` | `/api/courses/{id}` | Public | Retrieve course syllabus, modules, and lessons |
| `POST` | `/api/courses` | Instructor / Admin | Create a new course offering |
| `PUT` | `/api/courses/{id}` | Instructor / Admin | Update course metadata |
| `DELETE` | `/api/courses/{id}` | Instructor / Admin | Delete course |
| `POST` | `/api/courses/{id}/lessons` | Instructor / Admin | Add lesson (Video / Reading) to course |
| `PUT` | `/api/courses/lessons/{id}` | Instructor / Admin | Update lesson content |
| `DELETE` | `/api/courses/lessons/{id}` | Instructor / Admin | Delete lesson |

### Enrollments & Dynamic Progress (`/api/enrollments`, `/api/progress`)
| Method | Endpoint | Access | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/enrollments/my` | Student | Get all active enrollments with progress % |
| `POST` | `/api/enrollments/courses/{id}` | Student | Enroll in a course |
| `DELETE` | `/api/enrollments/courses/{id}` | Student | Unenroll / drop a course |
| `POST` | `/api/progress/lessons/{id}/toggle` | Student | Toggle lesson completion (updates progress %) |

### Quizzes & Assessments (`/api/quizzes`)
| Method | Endpoint | Access | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/quizzes/course/{id}` | Authenticated | Retrieve quiz questions for course |
| `POST` | `/api/quizzes/course/{id}` | Instructor / Admin | Create a new assessment with questions/options |
| `POST` | `/api/quizzes/{id}/submit` | Student | Submit answers; returns score, pass status & explanation |

### Badges & Achievements (`/api/badges`)
| Method | Endpoint | Access | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/badges/all` | Public | List all platform badges |
| `GET` | `/api/badges/my` | Authenticated | List badges earned by the student |

### Instructor & Administration (`/api/instructor`, `/api/admin`)
| Method | Endpoint | Access | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/instructor/courses` | Instructor / Admin | List courses authored by instructor |
| `GET` | `/api/instructor/courses/{id}/students` | Instructor / Admin | Table of enrolled students with % completion |
| `GET` | `/api/admin/analytics` | Admin | High-level system KPI metrics |
| `GET` | `/api/admin/users` | Admin | List all registered users |
| `PUT` | `/api/admin/users/{id}/role` | Admin | Promote or reassign user roles |

---

## 📬 Postman Testing Guide

The repository includes a ready-to-use collection: [`postman_collection.json`](./postman_collection.json).

### Quick Testing Walkthrough:
1. **Import**: Open Postman $\rightarrow$ Click **Import** $\rightarrow$ Select `postman_collection.json`.
2. **Authenticate**: Run `1. Authentication -> Login as Student`.
   - The token will be returned in the response.
   - Set the `token` variable or paste it as `Bearer <token>` in the Authorization header.
3. **Verify 40% Milestone**: Run `3. Enrollments -> Get My Enrollments`.
   - Verify `progressPercentage: 40` and `completedLessons: 4` out of 10.
4. **Advance Progress**: Run `3. Enrollments -> Toggle Lesson 5 Complete`.
   - Send `{"completed": true}` to `/api/progress/lessons/5/toggle`.
   - Observe progress increases to `50%` and awards `"Steady Pacer"`.
5. **Auto-Grade Quiz**: Run `4. Quizzes -> Submit Quiz Answers`.
   - Observe automatic grading returning `score: 100`, `passed: true`, and `"Quiz Ace"` badge.

---

## ⚙️ Local Setup & Execution

### Prerequisites
- **Java 21 LTS** installed (`java -version`)
- **Microsoft SQL Server** installed and running on default port `1433`
- Database: `learning_platform`

### 1. Database Configuration
Verify or update the connection settings in [`src/main/resources/application.properties`](./src/main/resources/application.properties):

```properties
spring.datasource.url=jdbc:sqlserver://localhost:1433;databaseName=learning_platform;encrypt=true;trustServerCertificate=true;
spring.datasource.username=learning_user
spring.datasource.password=Password123!
```

### 2. Run the Application
Use the included Maven wrapper:

```bash
# On Windows
.\mvnw.cmd spring-boot:run

# Or run the batch helper
.\run.cmd
```

### 3. Verify Health & OpenAPI Docs
- **Base REST API**: `http://localhost:8080/api`
- **Swagger UI (Interactive API Tester)**: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)
- **OpenAPI v3 Specification**: [http://localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs)

---

## 📄 License
This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.
