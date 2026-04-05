-- Insert Dummy Promblems
INSERT INTO problems (title, description, input_format, output_format, sample_input, sample_output) VALUES 
('Sum of Two Numbers', 'Write a program to calculate the sum of two integers.', 'Two space-separated integers on a single line.', 'The sum of the two integers.', '5 10', '15'),
('Even or Odd', 'Write a program to check if a number is even or odd.', 'A single integer.', 'Output "Even" if the number is even, otherwise "Odd".', '4', 'Even');

-- Insert Dummy Test Cases
INSERT INTO test_cases (problem_id, input, expected_output) VALUES 
(1, '5 10', '15'),
(1, '-5 5', '0'),
(1, '100 200', '300'),
(2, '4', 'Even'),
(2, '7', 'Odd'),
(2, '0', 'Even');
