-- ============================================
-- Test Contest Setup for Codeathon Platform
-- ============================================
-- Run this script to create a test contest with live dates
--
-- To execute:
-- mysql -u root -p contest_platform < test_contest_setup.sql
-- Or run in MySQL Workbench / command line
-- ============================================

USE contest_platform;

-- Clean up existing test data (optional - comment out if you want to keep existing data)
-- DELETE FROM test_case WHERE problem_id IN (SELECT id FROM problem WHERE contest_id = 100);
-- DELETE FROM submission WHERE problem_id IN (SELECT id FROM problem WHERE contest_id = 100);
-- DELETE FROM problem WHERE contest_id = 100;
-- DELETE FROM contest_participants WHERE contest_id = 100;
-- DELETE FROM contest WHERE id = 100;

-- ============================================
-- 1. Create a LIVE Contest (Running Now)
-- ============================================
INSERT INTO contest (id, title, description, start_time, end_time) VALUES 
(100, 'Codeathon Challenge 2025', 
 'A beginner-friendly live coding contest with algorithmic problems. Test your skills!', 
 DATE_SUB(NOW(), INTERVAL 1 HOUR),  -- Started 1 hour ago
 DATE_ADD(NOW(), INTERVAL 2 HOUR)); -- Ends in 2 hours

-- ============================================
-- 2. Create Test Problems
-- ============================================

-- Problem 1: Sum of Two Numbers (Very Easy)
INSERT INTO problem (id, title, description, difficulty, contest_id) VALUES 
(100, 'Sum of Two Numbers', 
'Write a program that reads two integers from input and outputs their sum.

**Input Format:**
Two space-separated integers: a and b

**Output Format:**
A single integer representing the sum of a and b

**Constraints:**
- -1000 ≤ a, b ≤ 1000

**Example:**
Input: 5 3
Output: 8', 
'Easy', 100);

-- Problem 2: Find Maximum (Easy)
INSERT INTO problem (id, title, description, difficulty, contest_id) VALUES 
(101, 'Find Maximum', 
'Write a program that reads three integers and outputs the largest one.

**Input Format:**
Three space-separated integers: a, b, and c

**Output Format:**
A single integer representing the maximum of the three numbers

**Constraints:**
- -1000 ≤ a, b, c ≤ 1000

**Example:**
Input: 5 12 8
Output: 12', 
'Easy', 100);

-- Problem 3: Palindrome Check (Medium)
INSERT INTO problem (id, title, description, difficulty, contest_id) VALUES 
(102, 'Palindrome String', 
'Write a program that checks if a given string is a palindrome (reads the same forwards and backwards).

**Input Format:**
A single line containing a string (no spaces)

**Output Format:**
Print "YES" if the string is a palindrome, "NO" otherwise

**Constraints:**
- 1 ≤ length of string ≤ 100
- String contains only lowercase English letters

**Example:**
Input: racecar
Output: YES', 
'Medium', 100);

-- ============================================
-- 3. Create Test Cases
-- ============================================

-- Test Cases for Problem 100 (Sum of Two Numbers)
INSERT INTO test_case (id, input_data, expected_output, is_public, problem_id) VALUES 
(1000, '5 3', '8', true, 100),
(1001, '10 20', '30', true, 100),
(1002, '-5 5', '0', false, 100),
(1003, '100 200', '300', false, 100),
(1004, '0 0', '0', false, 100);

-- Test Cases for Problem 101 (Find Maximum)
INSERT INTO test_case (id, input_data, expected_output, is_public, problem_id) VALUES 
(1005, '5 12 8', '12', true, 101),
(1006, '1 1 1', '1', true, 101),
(1007, '-5 -10 -3', '-3', false, 101),
(1008, '100 200 150', '200', false, 101),
(1009, '0 -1 1', '1', false, 101);

-- Test Cases for Problem 102 (Palindrome Check)
INSERT INTO test_case (id, input_data, expected_output, is_public, problem_id) VALUES 
(1010, 'racecar', 'YES', true, 102),
(1011, 'hello', 'NO', true, 102),
(1012, 'a', 'YES', false, 102),
(1013, 'abba', 'YES', false, 102),
(1014, 'abcd', 'NO', false, 102);

-- ============================================
-- 4. Create an Upcoming Contest (For Testing)
-- ============================================
INSERT INTO contest (id, title, description, start_time, end_time) VALUES 
(101, 'Weekend Coding Marathon', 
 'Advanced algorithms and data structures challenge. Coming soon!', 
 DATE_ADD(NOW(), INTERVAL 2 DAY),  -- Starts in 2 days
 DATE_ADD(NOW(), INTERVAL 2 DAY) + INTERVAL 3 HOUR); -- 3-hour duration

-- ============================================
-- 5. Verify Data
-- ============================================
SELECT '=== CONTESTS ===' AS '';
SELECT id, title, start_time, end_time, 
       CASE 
           WHEN NOW() < start_time THEN 'UPCOMING'
           WHEN NOW() BETWEEN start_time AND end_time THEN 'LIVE'
           ELSE 'ENDED'
       END AS status
FROM contest 
WHERE id >= 100
ORDER BY start_time;

SELECT '=== PROBLEMS ===' AS '';
SELECT p.id, p.title, p.difficulty, c.title AS contest
FROM problem p
JOIN contest c ON p.contest_id = c.id
WHERE p.id >= 100
ORDER BY p.id;

SELECT '=== TEST CASES COUNT ===' AS '';
SELECT p.id AS problem_id, p.title, COUNT(tc.id) AS test_cases
FROM problem p
LEFT JOIN test_case tc ON p.id = tc.problem_id
WHERE p.id >= 100
GROUP BY p.id, p.title
ORDER BY p.id;

-- ============================================
-- DONE! Your test contest is ready.
-- ============================================
-- Contest ID: 100 (LIVE NOW)
-- Problems: 3 (IDs: 100, 101, 102)
-- Test Cases: 15 total
-- 
-- Access at: http://localhost:3000
-- Backend API: http://localhost:8080/api/contests
-- ============================================
