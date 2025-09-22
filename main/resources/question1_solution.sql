-- SQL Solution for Question 1 (Registration Number 105 is ODD)
-- FINAL SOLUTION IMPLEMENTED

/*
Problem Statement:
Find the highest salary credited to an employee, excluding transactions on the 1st day of any month.

Tables:
1. DEPARTMENT: DEPARTMENT_ID (PK), DEPARTMENT_NAME
2. EMPLOYEE: EMP_ID (PK), FIRST_NAME, LAST_NAME, DOB, GENDER, DEPARTMENT (FK → DEPARTMENT_ID)
3. PAYMENTS: PAYMENT_ID (PK), EMP_ID (FK → EMPLOYEE), AMOUNT, PAYMENT_TIME

Required Output: SALARY, NAME, AGE, DEPARTMENT_NAME
*/

-- FINAL SOLUTION:
SELECT 
    p.AMOUNT AS SALARY,
    CONCAT(e.FIRST_NAME, ' ', e.LAST_NAME) AS NAME,
    FLOOR(DATEDIFF(CURDATE(), e.DOB) / 365) AS AGE,
    d.DEPARTMENT_NAME
FROM PAYMENTS p
JOIN EMPLOYEE e ON p.EMP_ID = e.EMP_ID
JOIN DEPARTMENT d ON e.DEPARTMENT = d.DEPARTMENT_ID
WHERE DAY(p.PAYMENT_TIME) <> 1
  AND p.AMOUNT = (
      SELECT MAX(AMOUNT)
      FROM PAYMENTS
      WHERE DAY(PAYMENT_TIME) <> 1
  );

-- This query:
-- 1. Joins all three tables to get complete employee information
-- 2. Excludes payments made on the 1st day of any month using DAY(p.PAYMENT_TIME) <> 1
-- 3. Finds the maximum salary from the filtered payments using subquery
-- 4. Returns: highest salary, full name, calculated age, and department name
