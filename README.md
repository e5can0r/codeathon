# 🏆 Codeathon - Real-Time Coding Contest Platform

A full-stack web application for hosting live coding competitions with real-time leaderboards, automated code execution, and instant feedback.

![Platform](https://img.shields.io/badge/Platform-Web-blue)
![Backend](https://img.shields.io/badge/Backend-Spring%20Boot-green)
![Frontend](https://img.shields.io/badge/Frontend-React-61DAFB)
![Database](https://img.shields.io/badge/Database-MySQL-orange)

## ✨ Features

- 🎯 **Live Contests** - Host real-time coding competitions with automatic status detection
- 👥 **User Management** - Quick join with username, no complex authentication
- 📝 **Problem Sets** - Support for multiple problems per contest with detailed descriptions
- 💻 **Multi-Language Support** - Python, Java, JavaScript, C++, Go
- ⚡ **Real-Time Execution** - Powered by Judge0 API with secure sandboxed execution
- 🏅 **Live Leaderboard** - Auto-updating rankings with solved problems tracking
- ✅ **Instant Feedback** - Real-time submission status (Queued → Running → Accepted)
- 📊 **Test Case Validation** - Automated validation against hidden test cases
- 🎨 **Modern UI** - Beautiful React interface with Tailwind CSS
- 🔄 **Async Processing** - Non-blocking code execution with polling

## 🏗️ Architecture

```
┌─────────────────┐      REST API     ┌──────────────────┐
│  React Frontend │ ◄────────────────► │  Spring Boot     │
│  (Vite + Tailwind)                   │  Backend         │
└─────────────────┘                    └──────────────────┘
                                              │
                                              │
                                              ▼
                                       ┌──────────────────┐
                                       │  MySQL Database  │
                                       └──────────────────┘
                                              │
                                              │
                                              ▼
                                       ┌──────────────────┐
                                       │  Judge0 API      │
                                       │  (RapidAPI)      │
                                       └──────────────────┘
```

## 🚀 Tech Stack

### Backend
- **Framework:** Spring Boot 3.x
- **Language:** Java 17
- **Database:** MySQL 8.0
- **ORM:** Hibernate/JPA
- **API:** RESTful with async processing
- **Code Execution:** Judge0 API (RapidAPI)
- **Build Tool:** Maven

### Frontend
- **Framework:** React 18
- **Build Tool:** Vite
- **Styling:** Tailwind CSS
- **Editor:** Monaco Editor (VS Code)
- **HTTP Client:** Axios
- **Routing:** React Router v6

### Infrastructure
- **Judge0:** Cloud-based code execution
- **WebClient:** Reactive HTTP client for Judge0 integration

## 📋 Prerequisites

- **Node.js** 16+ and npm
- **Java** 17+
- **MySQL** 8.0+
- **Maven** (or use included wrapper)
- **RapidAPI Account** (Free tier available)

## ⚙️ Installation & Setup

### 1. Clone the Repository

```bash
git clone https://github.com/yourusername/codeathon.git
cd codeathon
```

### 2. Database Setup

```bash
# Login to MySQL
mysql -u root -p

# Create database
CREATE DATABASE contest_platform;

# Import test data
mysql -u root -p contest_platform < test_contest_setup.sql
```

### 3. Backend Configuration

Edit `contest-platform/src/main/resources/application.properties`:

```properties
# Database
spring.datasource.url=jdbc:mysql://localhost:3306/contest_platform
spring.datasource.username=root
spring.datasource.password=YOUR_PASSWORD

# Judge0 API
judge0.api.url=https://judge0-ce.p.rapidapi.com
judge0.api.key=YOUR_RAPIDAPI_KEY
```

**Get Judge0 API Key:**
1. Go to https://rapidapi.com/judge0-official/api/judge0-ce
2. Sign up and subscribe to the **FREE plan** (50 requests/day)
3. Copy your API key

### 4. Start Backend

```bash
cd contest-platform
./mvnw spring-boot:run
```

Backend will start on `http://localhost:8080`

### 5. Start Frontend

```bash
cd frontend
npm install
npm run dev
```

Frontend will start on `http://localhost:3000`

## 🎮 Usage

### Creating a Contest

1. Import the test data using `test_contest_setup.sql`
2. This creates a live contest with 3 problems:
   - Sum of Two Numbers (Easy)
   - Find Maximum (Easy)
   - Palindrome Check (Medium)

### Joining a Contest

1. Open `http://localhost:3000`
2. Enter Contest ID: `100`
3. Enter your username
4. Click "Join Contest"

### Solving Problems

1. Select a problem from the tabs
2. Choose your programming language
3. Write your solution in the Monaco editor
4. Click "Submit Code"
5. Watch real-time status updates
6. See your rank on the leaderboard!

### Sample Solution (Python)

```python
# Problem: Sum of Two Numbers
a, b = map(int, input().split())
print(a + b)
```

## 📁 Project Structure

```
codeathon/
├── contest-platform/          # Spring Boot Backend
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/.../
│   │   │   │   ├── controller/    # REST API endpoints
│   │   │   │   ├── model/         # JPA entities
│   │   │   │   ├── repository/    # Data access layer
│   │   │   │   ├── service/       # Business logic
│   │   │   │   └── dto/           # Data transfer objects
│   │   │   └── resources/
│   │   │       └── application.properties
│   │   └── test/
│   └── pom.xml
│
├── frontend/                  # React Frontend
│   ├── src/
│   │   ├── components/       # React components
│   │   │   ├── CodeEditor.jsx
│   │   │   ├── Leaderboard.jsx
│   │   │   └── ProblemView.jsx
│   │   ├── pages/            # Page components
│   │   │   ├── HomePage.jsx
│   │   │   └── ContestPage.jsx
│   │   ├── services/         # API client
│   │   │   └── api.js
│   │   ├── App.jsx
│   │   └── main.jsx
│   ├── package.json
│   └── vite.config.js
│
├── test_contest_setup.sql    # Sample contest data
├── SAMPLE_SOLUTIONS.md       # Example solutions
└── README.md                 # This file
```

## 🔌 API Endpoints

### Contests
- `GET /api/contests` - Get all contests
- `GET /api/contests/{id}` - Get contest details
- `POST /api/contests/{id}/join` - Join a contest
- `GET /api/contests/{id}/leaderboard` - Get live leaderboard

### Submissions
- `POST /api/submissions` - Submit code for evaluation
- `GET /api/submissions/{id}` - Get submission status

### Request/Response Examples

**Join Contest:**
```json
POST /api/contests/100/join
{
  "username": "john_doe"
}

Response:
{
  "user_id": 1,
  "username": "john_doe",
  "contest_id": 100
}
```

**Submit Code:**
```json
POST /api/submissions
{
  "userId": 1,
  "problemId": 100,
  "sourceCode": "a, b = map(int, input().split())\nprint(a + b)",
  "languageId": "python"
}

Response:
{
  "submissionId": 123,
  "status": "PENDING",
  "message": "Submission created and queued"
}
```

**Get Submission Status:**
```json
GET /api/submissions/123

Response:
{
  "submissionId": 123,
  "status": "ACCEPTED",
  "stdout": "Test Case 1000: PASSED\nAll 5 test cases passed!",
  "time": "0.123s"
}
```

## 🎯 Execution Flow

1. **User submits code** → Frontend sends to backend
2. **Backend creates submission** → Stored in database with PENDING status
3. **Async processing starts** → Judge0Service processes submission
4. **For each test case:**
   - Send code + input to Judge0 API
   - Poll for result every 2 seconds
   - Compare output with expected output
5. **Update status** → ACCEPTED/WRONG_ANSWER/RUNTIME_ERROR
6. **Frontend polls** → Gets updated status every 2.5 seconds
7. **Leaderboard updates** → Refreshes every 20 seconds

## 🔧 Configuration

### Judge0 Language IDs
```java
Python 3:   71
Java:       62
JavaScript: 63
C++:        54
C:          50
Go:         60
```

### API Rate Limits (Free Plan)
- 50 requests/day
- 2 seconds execution timeout
- 128 MB memory limit

For production, upgrade to paid plan for unlimited requests.

## 🐛 Troubleshooting

### Backend won't start
- Check if MySQL is running
- Verify database credentials in `application.properties`
- Ensure port 8080 is not in use

### Frontend shows 404
- Verify backend is running on port 8080
- Check `vite.config.js` proxy settings

### Submissions fail with "Failed to create Judge0 submission"
- Verify RapidAPI key is correct
- Check you've subscribed to Judge0 CE API
- Ensure internet connection is active

### Leaderboard not updating
- Check browser console for errors
- Verify `/api/contests/{id}/leaderboard` endpoint is accessible
- Ensure contest ID is correct

## 📊 Database Schema

```sql
-- Core Tables
contests (id, title, description, start_time, end_time)
problems (id, title, description, difficulty, contest_id)
test_cases (id, input_data, expected_output, is_public, problem_id)
users (id, username, email, password)
submissions (id, user_id, problem_id, source_code, language, status, output)

-- Junction Tables
contest_participants (contest_id, user_id)
```

## 🚀 Deployment

### Backend (Spring Boot)
```bash
./mvnw clean package
java -jar target/contest-platform-0.0.1-SNAPSHOT.jar
```

### Frontend (React)
```bash
npm run build
# Deploy 'dist' folder to static hosting
```

### Production Considerations
- Use environment variables for secrets
- Enable HTTPS
- Configure CORS properly
- Set up database connection pooling
- Use production Judge0 API key
- Implement rate limiting
- Add authentication/authorization
- Set up monitoring and logging

## 🤝 Contributing

Contributions are welcome! Please feel free to submit a Pull Request.

## 📝 License

This project is licensed under the MIT License.



## 🙏 Acknowledgments

- [Judge0](https://judge0.com/) - Code execution engine
- [Monaco Editor](https://microsoft.github.io/monaco-editor/) - Code editor component
- [Spring Boot](https://spring.io/projects/spring-boot) - Backend framework
- [React](https://react.dev/) - Frontend library
- [Tailwind CSS](https://tailwindcss.com/) - CSS framework

---

⭐ If you find this project useful, please consider giving it a star!
