# Contest Platform Backend

A LeetCode-style coding contest platform with Docker-based code execution.

## Features

- ✅ REST API for contests, submissions, and leaderboards
- ✅ Docker-based code judge with resource limits (CPU, memory, time)
- ✅ Asynchronous submission processing
- ✅ MySQL database with JPA/Hibernate
- ✅ Pre-populated sample data (1 contest, 3 problems, multiple test cases)

## Tech Stack

- **Backend**: Spring Boot 3.3.5, Java 21
- **Database**: MySQL 8.0
- **Code Execution**: Docker with custom judge image
- **ORM**: Spring Data JPA / Hibernate

## Prerequisites

1. **Java 21** (JDK)
2. **Maven** 3.6+
3. **MySQL** 8.0+
4. **Docker** (for code execution)

## Setup Instructions

### 1. Database Setup

Create MySQL database:

```sql
CREATE DATABASE contest_platform;
```

Update `src/main/resources/application.yml` with your MySQL credentials:

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/contest_platform
    username: root
    password: YOUR_PASSWORD
```

### 2. Build Docker Judge Image

```bash
docker build -f Dockerfile.judge -t contest-judge:latest .
```

### 3. Run the Application

```bash
mvn clean install
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

### 4. Sample Data

The database is automatically populated with:
- 2 users (testuser1, testuser2)
- 1 contest (Spring Coding Challenge 2025)
- 3 problems:
  - **Problem 1**: Two Sum (Easy) - 4 test cases
  - **Problem 2**: Reverse String (Easy) - 4 test cases
  - **Problem 3**: Fibonacci (Medium) - 4 test cases

## API Endpoints

### 1. Get Contest Details
```http
GET /api/contests/{contestId}
```

**Example**:
```bash
curl http://localhost:8080/api/contests/1
```

### 2. Submit Code
```http
POST /api/submissions
Content-Type: application/json

{
  "userId": 1,
  "problemId": 1,
  "languageId": "java",
  "sourceCode": "import java.util.Scanner;\n\npublic class Solution {\n    public static void main(String[] args) {\n        Scanner sc = new Scanner(System.in);\n        int a = sc.nextInt();\n        int b = sc.nextInt();\n        System.out.println(a + b);\n    }\n}"
}
```

**Response**:
```json
{
  "submissionId": 1,
  "status": "PENDING",
  "message": "Submission created and queued"
}
```

### 3. Get Submission Status
```http
GET /api/submissions/{submissionId}
```

**Example**:
```bash
curl http://localhost:8080/api/submissions/1
```

**Response**:
```json
{
  "submissionId": 1,
  "status": "ACCEPTED",
  "stdout": "Test Case 1: PASSED\nTest Case 2: PASSED\n...",
  "time": 0.234
}
```

**Possible statuses**: `PENDING`, `RUNNING`, `ACCEPTED`, `WRONG_ANSWER`, `TIME_LIMIT_EXCEEDED`, `COMPILATION_ERROR`, `RUNTIME_ERROR`

### 4. Get Leaderboard
```http
GET /api/contests/{contestId}/leaderboard
```

**Example**:
```bash
curl http://localhost:8080/api/contests/1/leaderboard
```

**Response**:
```json
[
  {
    "username": "testuser1",
    "solvedProblems": 3
  },
  {
    "username": "testuser2",
    "solvedProblems": 1
  }
]
```

## Code Judge Architecture

### Docker-Based Execution

The platform uses **DockerJudgeService** which:

1. Creates a temporary directory with user's code
2. Runs `docker run` with:
   - **Memory limit**: 256MB
   - **CPU limit**: 0.5 cores
   - **Time limit**: 5 seconds
   - **Network**: Disabled
   - **Volume mount**: User code mounted into container
3. Compiles code (if Java)
4. Executes against all test cases with stdin/stdout
5. Compares output with expected output
6. Updates submission status in database
7. Cleans up containers and temporary files

### Supported Languages

- **Java** (JDK 21)
- **Python** (Python 3)

Can be extended to support C++, Go, etc. by modifying `DockerJudgeService.java`

## Project Structure

```
contest-platform/
├── src/main/java/com/ashish/contest_platform/
│   ├── config/           # AsyncConfig for async processing
│   ├── controller/       # REST endpoints
│   ├── dto/              # Request/Response DTOs
│   ├── model/            # JPA entities (Contest, Problem, Submission, User, TestCase)
│   ├── repository/       # Spring Data repositories
│   └── service/          # Business logic (DockerJudgeService, LeaderboardService)
├── src/main/resources/
│   ├── application.yml   # Configuration
│   └── data.sql          # Sample data
├── Dockerfile.judge      # Docker image for code execution
└── pom.xml               # Maven dependencies
```

## Testing the Platform

### Test Problem 1 (Two Sum) with Java:

```bash
curl -X POST http://localhost:8080/api/submissions \
  -H "Content-Type: application/json" \
  -d '{
    "userId": 1,
    "problemId": 1,
    "languageId": "java",
    "sourceCode": "import java.util.Scanner;\n\npublic class Solution {\n    public static void main(String[] args) {\n        Scanner sc = new Scanner(System.in);\n        int a = sc.nextInt();\n        int b = sc.nextInt();\n        System.out.println(a + b);\n    }\n}"
  }'
```

### Check submission status:

```bash
curl http://localhost:8080/api/submissions/1
```

## Security Notes

⚠️ **This is a demo implementation**. For production, add:

- User authentication (Spring Security + JWT)
- API rate limiting
- Input validation and sanitization
- Sandboxing enhancements (seccomp, AppArmor)
- Monitoring and logging
- Database connection pooling
- Caching (Redis)

## Troubleshooting

### Docker not found
Ensure Docker is installed and running:
```bash
docker --version
```

### Port 8080 already in use
Change port in `application.yml`:
```yaml
server:
  port: 8081
```

### Database connection error
- Verify MySQL is running: `mysql -u root -p`
- Check credentials in `application.yml`
- Ensure database exists: `CREATE DATABASE contest_platform;`

## License

MIT License
