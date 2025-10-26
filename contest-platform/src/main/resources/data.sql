-- Sample Users
INSERT INTO user (id, username, email, password) VALUES 
(1, 'testuser1', 'test1@example.com', 'password123'),
(2, 'testuser2', 'test2@example.com', 'password456');

-- Sample Contest
INSERT INTO contest (id, title, description, start_time, end_time) VALUES 
(1, 'Spring Coding Challenge 2025', 'A beginner-friendly contest with 3 problems', '2025-01-01 10:00:00', '2025-01-01 14:00:00');

-- Sample Problems (3 problems as required)
INSERT INTO problem (id, title, description, difficulty, contest_id) VALUES 
(1, 'Two Sum', 'Given two integers, output their sum.', 'Easy', 1),
(2, 'Reverse String', 'Given a string, output it in reverse order.', 'Easy', 1),
(3, 'Fibonacci', 'Given an integer n, output the nth Fibonacci number.', 'Medium', 1);

-- Test Cases for Problem 1 (Two Sum)
INSERT INTO test_case (id, input_data, expected_output, is_public, problem_id) VALUES 
(1, '2 3', '5', true, 1),
(2, '10 20', '30', true, 1),
(3, '-5 5', '0', false, 1),
(4, '100 200', '300', false, 1);

-- Test Cases for Problem 2 (Reverse String)
INSERT INTO test_case (id, input_data, expected_output, is_public, problem_id) VALUES 
(5, 'hello', 'olleh', true, 2),
(6, 'world', 'dlrow', true, 2),
(7, 'abc', 'cba', false, 2),
(8, 'test', 'tset', false, 2);

-- Test Cases for Problem 3 (Fibonacci)
INSERT INTO test_case (id, input_data, expected_output, is_public, problem_id) VALUES 
(9, '0', '0', true, 3),
(10, '1', '1', true, 3),
(11, '5', '5', false, 3),
(12, '10', '55', false, 3);
