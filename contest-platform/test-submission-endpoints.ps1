# Test Submission Endpoints
# Run this after restarting the Spring Boot application

Write-Host "===============================================" -ForegroundColor Cyan
Write-Host "Testing Submission Endpoints" -ForegroundColor Cyan
Write-Host "===============================================" -ForegroundColor Cyan
Write-Host ""

# Test 1: POST - Create a submission
Write-Host "Test 1: POST /api/submissions" -ForegroundColor Yellow
Write-Host "Creating a new submission for Problem 1 (Two Sum)..." -ForegroundColor Green

$submissionBody = @'
{
  "userId": 1,
  "problemId": 1,
  "languageId": "java",
  "sourceCode": "import java.util.Scanner;\n\npublic class Solution {\n    public static void main(String[] args) {\n        Scanner sc = new Scanner(System.in);\n        int a = sc.nextInt();\n        int b = sc.nextInt();\n        System.out.println(a + b);\n    }\n}"
}
'@

try {
    $response = Invoke-RestMethod -Uri "http://localhost:8080/api/submissions" `
                                   -Method POST `
                                   -Body $submissionBody `
                                   -ContentType "application/json"
    
    Write-Host "✓ SUCCESS!" -ForegroundColor Green
    Write-Host "Response:" -ForegroundColor Cyan
    $response | ConvertTo-Json -Depth 3
    
    $submissionId = $response.submissionId
    Write-Host ""
    
    # Test 2: GET - Fetch submission status
    Write-Host "Test 2: GET /api/submissions/$submissionId" -ForegroundColor Yellow
    Write-Host "Waiting 2 seconds for processing..." -ForegroundColor Green
    Start-Sleep -Seconds 2
    
    $statusResponse = Invoke-RestMethod -Uri "http://localhost:8080/api/submissions/$submissionId" `
                                        -Method GET
    
    Write-Host "✓ SUCCESS!" -ForegroundColor Green
    Write-Host "Response:" -ForegroundColor Cyan
    $statusResponse | ConvertTo-Json -Depth 3
    Write-Host ""
    
    # Check final status
    if ($statusResponse.status -eq "ACCEPTED") {
        Write-Host "✓ Submission ACCEPTED!" -ForegroundColor Green
    } elseif ($statusResponse.status -eq "PENDING" -or $statusResponse.status -eq "RUNNING") {
        Write-Host "⚠ Submission still processing. Check again later." -ForegroundColor Yellow
        Write-Host "Run: Invoke-RestMethod -Uri 'http://localhost:8080/api/submissions/$submissionId' -Method GET" -ForegroundColor Gray
    } else {
        Write-Host "✗ Submission failed with status: $($statusResponse.status)" -ForegroundColor Red
    }
    
} catch {
    Write-Host "✗ ERROR!" -ForegroundColor Red
    Write-Host "Status Code: $($_.Exception.Response.StatusCode.value__)" -ForegroundColor Red
    
    if ($_.Exception.Response) {
        $reader = [System.IO.StreamReader]::new($_.Exception.Response.GetResponseStream())
        $errorBody = $reader.ReadToEnd()
        Write-Host "Error Details: $errorBody" -ForegroundColor Red
    }
}

Write-Host ""
Write-Host "===============================================" -ForegroundColor Cyan
Write-Host "Additional Test Cases" -ForegroundColor Cyan
Write-Host "===============================================" -ForegroundColor Cyan

# Test 3: Wrong Answer submission
Write-Host ""
Write-Host "Test 3: Submit wrong solution" -ForegroundColor Yellow

$wrongSubmission = @'
{
  "userId": 1,
  "problemId": 1,
  "languageId": "java",
  "sourceCode": "import java.util.Scanner;\n\npublic class Solution {\n    public static void main(String[] args) {\n        Scanner sc = new Scanner(System.in);\n        int a = sc.nextInt();\n        int b = sc.nextInt();\n        System.out.println(a * b);\n    }\n}"
}
'@

try {
    $wrongResponse = Invoke-RestMethod -Uri "http://localhost:8080/api/submissions" `
                                       -Method POST `
                                       -Body $wrongSubmission `
                                       -ContentType "application/json"
    
    Write-Host "✓ Submission created with ID: $($wrongResponse.submissionId)" -ForegroundColor Green
    Write-Host "Expected result: WRONG_ANSWER" -ForegroundColor Cyan
    
} catch {
    Write-Host "✗ ERROR: $($_.Exception.Message)" -ForegroundColor Red
}

# Test 4: Python submission (Problem 2 - Reverse String)
Write-Host ""
Write-Host "Test 4: Submit Python solution for Problem 2" -ForegroundColor Yellow

$pythonSubmission = @'
{
  "userId": 2,
  "problemId": 2,
  "languageId": "python",
  "sourceCode": "s = input()\nprint(s[::-1])"
}
'@

try {
    $pythonResponse = Invoke-RestMethod -Uri "http://localhost:8080/api/submissions" `
                                        -Method POST `
                                        -Body $pythonSubmission `
                                        -ContentType "application/json"
    
    Write-Host "✓ Python submission created with ID: $($pythonResponse.submissionId)" -ForegroundColor Green
    
} catch {
    Write-Host "✗ ERROR: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host ""
Write-Host "===============================================" -ForegroundColor Cyan
Write-Host "Testing Complete!" -ForegroundColor Cyan
Write-Host "===============================================" -ForegroundColor Cyan
