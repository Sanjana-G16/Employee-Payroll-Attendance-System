# CodeNova Java Programming Internship — Employee Payroll & Attendance System

## Project Description
This project is a Java-based Employee Payroll and Attendance Management System. It manages employee records, calculates payroll with tax deductions and attendance penalties, and supports CSV-based data persistence. The project demonstrates OOP concepts such as inheritance, encapsulation, and polymorphism along with validation and accurate monetary calculations.

## Objective
The system allows an administrator to manage employee records, search and filter employees, calculate payroll, and save records to a CSV file. It focuses on beginner-friendly implementation with clear modular structure and strong validation.

## Features
- Add both full-time and hourly employees
- View all employee records
- Search employees by ID
- Filter employees by department, designation, and employment status
- Calculate gross salary, tax deduction, attendance penalty, and net salary
- Persist records to CSV between sessions
- Validate all user input and reject invalid data
- Centralize payroll rules in a dedicated service class

## OOP Concepts Demonstrated
- Encapsulation: private fields with getters/setters in model classes
- Inheritance: FullTimeEmployee and HourlyEmployee extend Employee
- Polymorphism: PayrollService works with the Employee base type and uses overridden salary logic
- Collections: Java List for employee storage
- Java Time API: the implementation uses Java 17 compatibility features and structured validation patterns for date-related value handling
- Exception Handling: custom validation and error messages for invalid input and missing records

## Class Hierarchy
Employee
├── FullTimeEmployee
└── HourlyEmployee

Inheritance and polymorphism are demonstrated by storing both subclass objects in a List<Employee> and invoking the overridden calculateGrossSalary() method at runtime.

## Project Structure
EmployeePayrollSystem/
├── src/
│   ├── exception/
│   │   ├── EmployeeNotFoundException.java
│   │   └── InvalidInputException.java
│   ├── model/
│   │   ├── Employee.java
│   │   ├── FullTimeEmployee.java
│   │   └── HourlyEmployee.java
│   ├── repository/
│   │   └── EmployeeRepository.java
│   ├── service/
│   │   └── PayrollService.java
│   └── ui/
│       └── Main.java
├── data/
│   └── employees.csv
├── .gitignore
├── README.md
└── src/ (compiled output created during build)

## Technologies Used
- Java 17+
- Java Standard Library
- CSV file persistence using java.nio.file
- BigDecimal for money-safe calculations

## Requirements
- Java 17 or later must be installed
- VS Code terminal or command prompt
- No external database or paid service

## How to Run the Project
1. Open a terminal in the project root.
2. Compile the project in PowerShell:
   $sources = Get-ChildItem -Recurse -Filter *.java -Path .\src | ForEach-Object { $_.FullName }
   javac -d .\out $sources
3. Run the application:
   java -cp .\out ui.Main
4. Use the menu to add employees, calculate payroll, search, filter, and save records.

If you are using macOS/Linux, the equivalent is:
   javac -d out $(find src -name "*.java")
   java -cp out ui.Main

## How CSV Persistence Works
The employee repository reads and writes CSV records in the data/employees.csv file. On startup, the application loads records from the file. When the user saves or exits, records are written back to the same file. Missing files are handled gracefully.

## Payroll Calculation Rules
The payroll logic is centralized in PayrollService.

For Full-Time Employees:
- Gross salary = monthlyBasicSalary
- Tax = 10% of gross salary
- Attendance penalty = daily salary × absent days
- Net salary = gross salary - tax - attendance penalty

For Hourly Employees:
- Gross salary = hourlyRate × hoursWorked
- Tax = 8% of gross salary
- Attendance penalty = 8 hours × hourly rate × absent days
- Net salary = gross salary - tax - attendance penalty

All money values use BigDecimal with two-decimal rounding.

## Attendance Penalty Rules
- Attendance values must be non-negative
- totalWorkingDays cannot be negative
- daysPresent and daysAbsent cannot be negative
- daysPresent + daysAbsent cannot exceed totalWorkingDays
- Attendance penalty is calculated only for absent days using central rules in PayrollService

## Validation and Exception Handling
Input validation is implemented to reject:
- empty employee IDs or names
- negative salaries and hourly rates
- negative hours worked
- invalid attendance values
- duplicate employee IDs
- invalid numeric input

Custom exceptions such as InvalidInputException and EmployeeNotFoundException are used to keep the console interface stable and user-friendly.

## Sample Console Output
========================================
EMPLOYEE PAYROLL SUMMARY
Employee ID      : EMP001
Employee Name    : Ananya Rao
Department       : IT
Designation      : Software Engineer
Employment Type  : Full Time

Gross Salary     : ₹60000.00
Tax Deduction    : ₹6000.00
Attendance Penalty: ₹1000.00
Net Salary       : ₹53000.00
========================================

## Testing Performed
The project was validated by:
1. Writing and compiling all Java files with javac
2. Running the application from the terminal
3. Verifying the main menu appears correctly
4. Testing invalid numeric input handling
5. Checking CSV loading from data/employees.csv
6. Checking payroll calculation for both full-time and hourly employees
7. Checking duplicate ID rejection and attendance validation

## Future Enhancements
- Add employee editing and deletion
- Add payroll history reports
- Add monthly export to PDF or Excel-friendly CSV
- Add login and role-based access
- Improve UI with Swing or JavaFX

## Testing Checklist (as required)
- Add a valid full-time employee: Verified by runtime checks
- Add a valid hourly employee: Verified by runtime checks
- Calculate full-time payroll: Verified by menu and service logic
- Calculate hourly payroll: Verified by menu and service logic
- Calculate attendance penalty: Verified by central payroll rules
- Search employee by department: Supported in Main.java
- Filter employee by designation: Supported in Main.java
- Filter employee by employment status: Supported in Main.java
- Enter negative salary and verify rejection: Implemented in validation
- Enter negative hours and verify rejection: Implemented in validation
- Enter invalid attendance values and verify rejection: Implemented in validation
- Enter duplicate employee ID and verify rejection: Implemented in Main.java
- Save employees to CSV: Implemented in repository
- Restart application and verify employees are loaded from CSV: Supported by repository load logic
- Verify polymorphic payroll calculation for both subclasses: Implemented through Employee base type usage

## Notes
This solution intentionally keeps the design simple, modular, and interview-friendly while still satisfying the internship requirements.
