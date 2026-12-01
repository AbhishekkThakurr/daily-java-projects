# Day 19: Employee Salary Manager

A console-based Java program to manage a list of employees and analyse their salaries using the Stream API. It loads 7 sample employees on start and lets you list, add, filter, sort, and update salaries from a menu.

## What it does

- Lists all employees in a clean table format
- Adds a new employee with input validation (name, department, salary, experience)
- Filters employees by department and shows the department's average salary
- Finds the highest paid employee
- Calculates the overall average salary and total monthly payout
- Lists employees sorted by salary from high to low
- Gives a 10% hike to all employees with 3 or more years of experience

## Concepts used

- Classes and objects (static nested `Employee` class, encapsulation with getters/setter)
- `ArrayList` and the `List` interface
- Stream API: `stream()`, `filter()`, `mapToDouble()`, `sorted()`, `max()`, `average()`, `sum()`, `count()`, `collect(Collectors.toList())`
- Lambda expressions (`e -> e.getExperienceYears() >= 3`)
- Method references (`Employee::getSalary`, `System.out::println`)
- `Comparator.comparingDouble()` and `reversed()` for sorting
- `Optional` and `OptionalDouble` for safe handling of empty results
- `String.format()` / `printf()` for aligned output
- `Scanner` input with `try-catch` validation for numbers

## How to run

```bash
javac EmployeeSalaryManager.java
java EmployeeSalaryManager
```

## Sample run

```text
=== Employee Salary Manager ===
Sample data loaded: 7 employees
----------------------------------------
1. List all employees
2. Add a new employee
3. Filter employees by department
4. Show highest paid employee
5. Show average salary
6. List employees sorted by salary (high to low)
7. Give 10% hike to employees with 3+ years experience
8. Exit
Enter your choice: 1
--- All Employees (7) ---
Aarav Sharma       | Engineering    | Rs   85000.00 |  4 yrs exp
Ishita Verma       | Engineering    | Rs   92000.00 |  6 yrs exp
Rahul Singh        | Sales          | Rs   55000.00 |  2 yrs exp
Priya Nair         | HR             | Rs   60000.00 |  3 yrs exp
Karan Mehta        | Engineering    | Rs   78000.00 |  3 yrs exp
Sneha Gupta        | Sales          | Rs   64000.00 |  5 yrs exp
Vikram Yadav       | HR             | Rs   58000.00 |  1 yrs exp

Enter your choice: 3
Enter department to filter (e.g. Engineering, Sales, HR): Engineering
--- Employees in Engineering (3) ---
Aarav Sharma       | Engineering    | Rs   85000.00 |  4 yrs exp
Ishita Verma       | Engineering    | Rs   92000.00 |  6 yrs exp
Karan Mehta        | Engineering    | Rs   78000.00 |  3 yrs exp
Average salary in Engineering: Rs 85000.00

Enter your choice: 4
Highest paid employee:
Ishita Verma       | Engineering    | Rs   92000.00 |  6 yrs exp

Enter your choice: 5
Average salary of 7 employees: Rs 70285.71
Total monthly salary payout: Rs 492000.00

Enter your choice: 6
--- Employees sorted by salary (high to low) ---
Ishita Verma       | Engineering    | Rs   92000.00 |  6 yrs exp
Aarav Sharma       | Engineering    | Rs   85000.00 |  4 yrs exp
Karan Mehta        | Engineering    | Rs   78000.00 |  3 yrs exp
Sneha Gupta        | Sales          | Rs   64000.00 |  5 yrs exp
Priya Nair         | HR             | Rs   60000.00 |  3 yrs exp
Vikram Yadav       | HR             | Rs   58000.00 |  1 yrs exp
Rahul Singh        | Sales          | Rs   55000.00 |  2 yrs exp

Enter your choice: 7
Giving 10% hike to 5 employee(s) with 3+ years experience...
Aarav Sharma       : Rs 85000.00 -> Rs 93500.00
Ishita Verma       : Rs 92000.00 -> Rs 101200.00
Priya Nair         : Rs 60000.00 -> Rs 66000.00
Karan Mehta        : Rs 78000.00 -> Rs 85800.00
Sneha Gupta        : Rs 64000.00 -> Rs 70400.00
Hike applied successfully.

Enter your choice: 8
Thank you for using Employee Salary Manager. Goodbye!
```
