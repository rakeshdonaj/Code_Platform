# Online Code Judge with AI Feedback

A full-stack Spring Boot and vanilla JS application for executing user code against test cases with AI feedback based on heuristics.

## Prerequisites
- Java 17 or higher
- Maven (`mvn`)
- MySQL 8+

## Database Setup

1. Open your MySQL client or CLI.
2. The `application.properties` uses `createDatabaseIfNotExist=true` and `ddl-auto=update`, which means Spring Boot will create the DB and tables for you automatically!
3. Alternatively, you can find manual setup files in the `database` folder.

If you wish to hydrate your database with dummy problems and test cases:
1. Wait for Spring Boot to start for the first time (it will create the tables).
2. Execute the queries inside `database/data.sql` to populate `problems` and `test_cases`.

## Running the Backend

1. Open a terminal in the root directory.
2. Ensure you have maven installed.
3. Run the following command:
   ```bash
   mvn spring-boot:run
   ```
4. The API will be available at `http://localhost:8080`.

## Running the Frontend

The frontend consists of vanilla HTML/JS/CSS files that use the `fetch` API. Due to CORS setting in Spring Boot, you don't even need a web server to test it.
- **Option 1**: Simply double-click `frontend/index.html` to open it directly in your browser (`file://...`).
- **Option 2 (Preferred)**: Serve using Python or VSCode Live Server.
   ```bash
   cd frontend
   python -m http.server 3000
   ```
   Then visit `http://localhost:3000`.

## Sample API Requests (Postman)

### 1. Register User
- **URL**: `POST http://localhost:8080/auth/register`
- **Body** (JSON):
```json
{
  "email": "user@test.com",
  "password": "password123",
  "name": "Jane Coder"
}
```

### 2. Login User
- **URL**: `POST http://localhost:8080/auth/login`
- **Body** (JSON):
```json
{
  "email": "user@test.com",
  "password": "password123"
}
```
*(Copy the token from the response)*

### 3. List Problems
- **URL**: `GET http://localhost:8080/problems`
- **Headers**:
  `Authorization: Bearer <TOKEN>`

### 4. Submit Code
- **URL**: `POST http://localhost:8080/submissions/submit`
- **Headers**:
  `Authorization: Bearer <TOKEN>`
- **Body** (JSON):
```json
{
  "problemId": 1,
  "language": "java",
  "code": "import java.util.Scanner;\n\npublic class Main {\n    public static void main(String[] args) {\n        Scanner scanner = new Scanner(System.in);\n        int a = scanner.nextInt();\n        int b = scanner.nextInt();\n        System.out.println(Math.abs(a + b));\n    }\n}"
}
```

*(Note: Ensure your class is named `Main` and has `public static void main`)*
