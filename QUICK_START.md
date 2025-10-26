# Quick Start Guide - Test Your Contest Platform

Follow these steps to set up and test your Codeathon platform:

## Step 1: Run the SQL Script

Open MySQL command line or MySQL Workbench and run:

```bash
mysql -u root -p
```

Enter password: `vyn8uy5z`

Then execute the script:

```sql
source C:/Users/h/Desktop/codeathon/test_contest_setup.sql
```

Or copy-paste the contents of `test_contest_setup.sql` into MySQL Workbench and execute.

### What This Creates:
- ✅ **1 Live Contest** - "Codeathon Challenge 2025" (running now for 2 hours)
- ✅ **1 Upcoming Contest** - "Weekend Coding Marathon" (starts in 2 days)
- ✅ **3 Problems** - Sum, Find Maximum, Palindrome Check
- ✅ **15 Test Cases** - 5 per problem (mix of public/hidden)

## Step 2: Start the Backend

```bash
cd C:\Users\h\Desktop\codeathon\contest-platform
./mvnw spring-boot:run
```

Or run from your IDE (IntelliJ/Eclipse).

**Wait for:** `Started ContestPlatformApplication` in the logs.

## Step 3: Start the Frontend

Open a new terminal:

```bash
cd C:\Users\h\Desktop\codeathon\frontend
npm run dev
```

**Access:** http://localhost:3000

## Step 4: Test the Platform

### A. Homepage
1. Open http://localhost:3000
2. You should see 2 contests:
   - **"Codeathon Challenge 2025"** with green "Live Now" badge
   - **"Weekend Coding Marathon"** with blue "Upcoming" badge

### B. Join Contest
1. Click "Join Contest" on the live contest
2. Enter any username (e.g., "testuser")
3. Click "Join"

### C. Solve a Problem
1. You'll see the contest page with 3 problems
2. Click on "Sum of Two Numbers"
3. Select "Python" from language dropdown
4. Copy this code:
   ```python
   a, b = map(int, input().split())
   print(a + b)
   ```
5. Click "Submit Code"

### D. Watch Real-Time Updates
You should see:
- Status changes: "Queued" → "Running" → "Accepted"
- Score displayed
- Test cases passed count
- Leaderboard updates automatically

## Troubleshooting

### Contest Not Showing?
```sql
-- Check contests in database
SELECT id, title, start_time, end_time FROM contest WHERE id >= 100;
```

### Backend Not Starting?
- Check if MySQL is running
- Verify database `contest_platform` exists
- Check port 8080 is not in use

### Frontend Shows Error?
- Check browser console (F12)
- Verify backend is running on port 8080
- Check CORS is enabled in backend

### Submission Stuck?
- Verify Judge0 API is configured correctly
- Check `application.properties` has valid Judge0 URL
- May need Judge0 API key for RapidAPI

## Test Data Summary

| Entity | ID Range | Count |
|--------|----------|-------|
| Contests | 100-101 | 2 |
| Problems | 100-102 | 3 |
| Test Cases | 1000-1014 | 15 |

## Sample Solutions

Check `SAMPLE_SOLUTIONS.md` for working code in Python, JavaScript, Java, and C++ for all three problems!

## What to Test

- ✅ Contest listing with status badges
- ✅ Join functionality
- ✅ Problem viewing with examples
- ✅ Code editor with syntax highlighting
- ✅ Code submission
- ✅ Real-time status polling
- ✅ Leaderboard updates
- ✅ Multiple problem navigation
- ✅ Different programming languages

## Expected Behavior

1. **Homepage**: Shows 2 contests, one live (green), one upcoming (blue)
2. **Join**: Creates user, adds to contest, navigates to contest page
3. **Contest Page**: 3-column layout (problem, editor, leaderboard)
4. **Submission**: Polls every 2.5s, shows live status
5. **Leaderboard**: Updates every 20s, highlights your entry

Enjoy testing! 🚀
