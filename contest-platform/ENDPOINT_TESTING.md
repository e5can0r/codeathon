# Testing Submission Endpoints

## Current Status

Your endpoints are **configured correctly** but the application needs to be **restarted** to load the updated `SubmissionRequest` DTO.

### Issue Fixed
The `SubmissionRequest` DTO had an unused `contestId` field that was causing validation errors. This has been removed.

---

## How to Restart the Application

### Option 1: Stop and Restart with Maven
```powershell
# Stop the current process (if running in terminal, press Ctrl+C)
# Then restart:
mvn spring-boot:run
```

### Option 2: Kill process and restart
```powershell
# Kill the current Java process
Stop-Process -Id 28212 -Force

# Rebuild and start
mvn clean install
mvn spring-boot:run
```

---

## Testing the Endpoints

### Automated Test Script
After restarting, run the provided test script:

```powershell
.\test-submission-endpoints.ps1
```

This will automatically test:
1. ✅ POST /api/submissions (correct solution)
2. ✅ GET /api/submissions/{id}
3. ✅ Wrong answer submission
4. ✅ Python submission

---

## Manual Testing

### 1. POST - Create Submission

**Endpoint:** `POST http://localhost:8080/api/submissions`

**Request Body:**
```json
{
  "userId": 1,
  "problemId": 1,
  "languageId": "java",
  "sourceCode": "import java.util.Scanner;\n\npublic class Solution {\n    public static void main(String[] args) {\n        Scanner sc = new Scanner(System.in);\n        int a = sc.nextInt();\n        int b = sc.nextInt();\n        System.out.println(a + b);\n    }\n}"
}
```

**PowerShell Command:**
```powershell
$body = @'
{
  "userId": 1,
  "problemId": 1,
  "languageId": "java",
  "sourceCode": "import java.util.Scanner;\n\npublic class Solution {\n    public static void main(String[] args) {\n        Scanner sc = new Scanner(System.in);\n        int a = sc.nextInt();\n        int b = sc.nextInt();\n        System.out.println(a + b);\n    }\n}"
}
'@

Invoke-RestMethod -Uri "http://localhost:8080/api/submissions" -Method POST -Body $body -ContentType "application/json"
```

**Expected Response:**
```json
{
  "submissionId": 1,
  "status": "PENDING",
  "stdout": null,
  "stderr": null,
  "compileOutput": null,
  "time": null,
  "message": "Submission created and queued"
}
```

---

### 2. GET - Check Submission Status

**Endpoint:** `GET http://localhost:8080/api/submissions/{submissionId}`

**PowerShell Command:**
```powershell
# Replace {id} with the submission ID from previous response
Invoke-RestMethod -Uri "http://localhost:8080/api/submissions/1" -Method GET
```

**Expected Response (Processing):**
```json
{
  "submissionId": 1,
  "status": "RUNNING",
  "stdout": null,
  "stderr": null,
  "compileOutput": null,
  "time": null,
  "message": null
}
```

**Expected Response (Completed - Success):**
```json
{
  "submissionId": 1,
  "status": "ACCEPTED",
  "stdout": "Test Case 1: PASSED\nTest Case 2: PASSED\nTest Case 3: PASSED\nTest Case 4: PASSED\n",
  "stderr": null,
  "compileOutput": null,
  "time": 0.234,
  "message": null
}
```

**Expected Response (Failed):**
```json
{
  "submissionId": 2,
  "status": "WRONG_ANSWER",
  "stdout": "Expected: 5\nActual: 6",
  "stderr": null,
  "compileOutput": null,
  "time": 0.156,
  "message": null
}
```

---

## Possible Submission Statuses

| Status | Description |
|--------|-------------|
| `PENDING` | Submission received, waiting to be processed |
| `RUNNING` | Code is currently being executed |
| `ACCEPTED` | All test cases passed ✅ |
| `WRONG_ANSWER` | Output doesn't match expected result |
| `TIME_LIMIT_EXCEEDED` | Code took too long (>5 seconds) |
| `COMPILATION_ERROR` | Code failed to compile |
| `RUNTIME_ERROR` | Code crashed during execution |

---

## Testing Different Scenarios

### Test Case 1: Correct Solution (Java)
```json
{
  "userId": 1,
  "problemId": 1,
  "languageId": "java",
  "sourceCode": "import java.util.Scanner;\n\npublic class Solution {\n    public static void main(String[] args) {\n        Scanner sc = new Scanner(System.in);\n        int a = sc.nextInt();\n        int b = sc.nextInt();\n        System.out.println(a + b);\n    }\n}"
}
```
**Expected:** `ACCEPTED`

---

### Test Case 2: Wrong Answer (Java)
```json
{
  "userId": 1,
  "problemId": 1,
  "languageId": "java",
  "sourceCode": "import java.util.Scanner;\n\npublic class Solution {\n    public static void main(String[] args) {\n        Scanner sc = new Scanner(System.in);\n        int a = sc.nextInt();\n        int b = sc.nextInt();\n        System.out.println(a * b);\n    }\n}"
}
```
**Expected:** `WRONG_ANSWER`

---

### Test Case 3: Python Solution (Problem 2 - Reverse String)
```json
{
  "userId": 2,
  "problemId": 2,
  "languageId": "python",
  "sourceCode": "s = input()\nprint(s[::-1])"
}
```
**Expected:** `ACCEPTED`

---

### Test Case 4: Compilation Error (Java)
```json
{
  "userId": 1,
  "problemId": 1,
  "languageId": "java",
  "sourceCode": "public class Solution {\n    public static void main(String[] args) {\n        System.out.println(\"Missing semicolon\")\n    }\n}"
}
```
**Expected:** `COMPILATION_ERROR`

---

### Test Case 5: Runtime Error (Java)
```json
{
  "userId": 1,
  "problemId": 1,
  "languageId": "java",
  "sourceCode": "public class Solution {\n    public static void main(String[] args) {\n        int[] arr = new int[1];\n        System.out.println(arr[10]);\n    }\n}"
}
```
**Expected:** `RUNTIME_ERROR`

---

## Troubleshooting

### Error: "The remote server returned an error: (400) Bad Request"
**Solution:** Application needs to be restarted after code changes.

### Error: "Cannot bind parameter 'Headers'"
**Solution:** Use `Invoke-RestMethod` instead of `curl` in PowerShell.

### Error: Docker not found
**Solution:** Ensure Docker Desktop is running:
```powershell
docker --version
```

### Submission stuck in PENDING
**Possible causes:**
1. Docker image not built: `docker build -f Dockerfile.judge -t contest-judge:latest .`
2. Docker daemon not running
3. Check application logs for errors

---

## Quick Health Check

```powershell
# Check if app is running
netstat -ano | findstr :8080

# Test contest endpoint (should work without restart)
Invoke-RestMethod -Uri "http://localhost:8080/api/contests/1" -Method GET

# Test leaderboard (should work without restart)
Invoke-RestMethod -Uri "http://localhost:8080/api/contests/1/leaderboard" -Method GET
```

---

## Expected Workflow

1. User submits code via `POST /api/submissions`
2. Server creates submission with status `PENDING`
3. Async worker picks up submission, changes to `RUNNING`
4. Docker container executes code against test cases
5. Result is saved: `ACCEPTED`, `WRONG_ANSWER`, etc.
6. User polls `GET /api/submissions/{id}` to check status

**Note:** Docker-based execution may take 2-5 seconds per submission depending on the language and test cases.
