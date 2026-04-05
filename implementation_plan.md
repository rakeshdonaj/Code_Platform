# Online Code Judge with AI Feedback

We will build a full-stack Spring Boot and vanilla HTML/JS/CSS application serving as an Online Code Judge. The backend will process submitted code, run it against test cases, evaluate metrics, and offer rule-based feedback on common errors.

## User Review Required

> [!IMPORTANT]
> - **Maven Wrapper Context:** The environment does not currently have Maven installed globally. I will assume either you have Maven available, or I can provide you with instructions to install Maven to build this application. Alternatively, you can use an IDE like IntelliJ which embeds Maven. Let me know if you prefer me downloading a standard `mvnw` (Maven Wrapper) into the project root?
> - **Process Execution Security:** The application uses `ProcessBuilder` to execute submitted user code on the host machine. In a production environment, this is extremely dangerous and requires robust sandboxing (containers/cgroups). For this local implementation, no aggressive sandboxing will be applied. It will compile and run using local `javac`/`java`.
> - **Database Authentication:** Do you have a specific MySQL username and password to use, or should I leave `root` and `YOUR_PASSWORD` as placeholders in `application.properties`?

## Proposed Changes

We will split the implementation into logically separated packages.

### Root Configs & Project Structure
#### [NEW] `pom.xml`
Defines Maven dependencies including Spring Boot Web, Data JPA, Security, MySQL Connector, JJWT, and Lombok.

#### [NEW] `src/main/resources/application.properties`
Database configuration (`spring.datasource.*`), Hibernate settings (`spring.jpa.hibernate.ddl-auto=update`), and JWT Secret configuration.

#### [NEW] `src/main/java/com/codejudge/CodeJudgeApplication.java`
Spring Boot application entry point.

---

### Database Configurations
#### [NEW] `database/schema.sql` 
SQL script to define tables if you prefer manual execution rather than relying on `ddl-auto=update`.
#### [NEW] `database/data.sql`
Dummy data script containing sample problems and test cases.

---

### Backend Models (Entities)
#### [NEW] `src/main/java/com/codejudge/model/User.java`
#### [NEW] `src/main/java/com/codejudge/model/Role.java`
#### [NEW] `src/main/java/com/codejudge/model/Problem.java`
#### [NEW] `src/main/java/com/codejudge/model/Submission.java`
#### [NEW] `src/main/java/com/codejudge/model/TestCase.java`

---

### Security & JWT
#### [NEW] `src/main/java/com/codejudge/security/JwtUtil.java`
#### [NEW] `src/main/java/com/codejudge/security/JwtAuthenticationFilter.java`
#### [NEW] `src/main/java/com/codejudge/security/SecurityConfig.java`
#### [NEW] `src/main/java/com/codejudge/security/CustomUserDetailsService.java`

---

### Repositories
#### [NEW] `src/main/java/com/codejudge/repository/UserRepository.java`
#### [NEW] `src/main/java/com/codejudge/repository/ProblemRepository.java`
#### [NEW] `src/main/java/com/codejudge/repository/SubmissionRepository.java`
#### [NEW] `src/main/java/com/codejudge/repository/TestCaseRepository.java`

---

### Services
#### [NEW] `src/main/java/com/codejudge/service/AuthService.java`
#### [NEW] `src/main/java/com/codejudge/service/ProblemService.java`
#### [NEW] `src/main/java/com/codejudge/service/CodeExecutionEngine.java`
The core engine executing Java code via `ProcessBuilder`, scoring against Test Cases, and generating AI feedback based on compilation/runtime output.
#### [NEW] `src/main/java/com/codejudge/service/SubmissionService.java`
#### [NEW] `src/main/java/com/codejudge/service/LeaderboardService.java`

---

### Controllers
#### [NEW] `src/main/java/com/codejudge/controller/AuthController.java`
#### [NEW] `src/main/java/com/codejudge/controller/ProblemController.java`
#### [NEW] `src/main/java/com/codejudge/controller/SubmissionController.java`
#### [NEW] `src/main/java/com/codejudge/controller/LeaderboardController.java`

---

### Frontend (Static Files)
Instead of serving them from the Spring app, we'll configure CORS in the backend and use vanilla HTML/CSS/JS communicating over fetch APIs. A modern, premium aesthetic design will be applied as requested.
#### [NEW] `frontend/index.html` (Landing & Problem List - handles auth flow)
#### [NEW] `frontend/login.html` (Login and Registration Flow)
#### [NEW] `frontend/problem.html` (Problem Detail + Code Editor + AI Feedback + Submission Results)
#### [NEW] `frontend/leaderboard.html` (Leaderboard visualization)
#### [NEW] `frontend/css/styles.css` (Premium Vanilla CSS stylings, dynamic micro-interactions, layout grids)
#### [NEW] `frontend/js/api.js` (Central API client & token logic)
#### [NEW] `frontend/js/app.js` (Component states, event listeners)

## Open Questions

- What level of Java compatibility are you aiming for in terms of user submitted code? (For simplicity, compiling the script with host's `javac` should match your local version, e.g. Java 21).

## Verification Plan

### Automated Tests
- I will run maven build commands locally (if Maven was available or via IDE) to ensure the code complies without syntax errors.

### Manual Verification
- You will need to spin up the backend via your IDE or after installing Maven (`mvn spring-boot:run`).
- You will be provided with API examples through a text file.
- The UI can be opened directly as static HTML pages in any browser, relying on CORS.
