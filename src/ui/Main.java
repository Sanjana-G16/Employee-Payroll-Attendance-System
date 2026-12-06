package ui;

import exception.EmployeeNotFoundException;
import exception.InvalidInputException;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.stream.Collectors;
import model.Employee;
import model.FullTimeEmployee;
import model.HourlyEmployee;
import repository.EmployeeRepository;
import service.PayrollService;
import service.PayrollService.PayrollSummary;

public class Main {
    private static final Scanner SCANNER = new Scanner(System.in);
    private static final PayrollService PAYROLL_SERVICE = new PayrollService();
    private static final EmployeeRepository EMPLOYEE_REPOSITORY = new EmployeeRepository();
    private static final List<Employee> EMPLOYEES = new ArrayList<>();

    public static void main(String[] args) {
        loadEmployeesFromFile();

        boolean running = true;
        while (running) {
            printMenu();
            String choice = readRequiredText("Enter your choice: ");

            try {
                switch (choice.trim()) {
                    case "1" -> addEmployee();
                    case "2" -> viewAllEmployees();
                    case "3" -> calculatePayroll();
                    case "4" -> searchEmployee();
                    case "5" -> filterEmployees();
                    case "6" -> saveEmployees();
                    case "7" -> {
                        System.out.println("Saving employee records before exit...");
                        saveEmployees();
                        running = false;
                        System.out.println("Thank you for using the CodeNova Payroll System.");
                    }
                    default -> System.out.println("Invalid menu option. Please choose a number from 1 to 7.");
                }
            } catch (IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (Exception e) {
                System.out.println("Unexpected error: " + e.getMessage());
            }
        }
    }

    private static void loadEmployeesFromFile() {
        try {
            EMPLOYEES.addAll(EMPLOYEE_REPOSITORY.loadEmployees());
            if (EMPLOYEES.isEmpty()) {
                System.out.println("No employee records found. Starting with an empty system.");
            }
        } catch (IOException e) {
            System.out.println("Warning: unable to load employee records. " + e.getMessage());
        }
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("========== EMPLOYEE PAYROLL SYSTEM ==========");
        System.out.println("1. Add Employee");
        System.out.println("2. View All Employees");
        System.out.println("3. Calculate Payroll");
        System.out.println("4. Search Employee");
        System.out.println("5. Filter Employees");
        System.out.println("6. Save Employees");
        System.out.println("7. Exit");
        System.out.println("=============================================");
    }

    private static void addEmployee() throws InvalidInputException {
        System.out.println("\nChoose employee type:");
        System.out.println("1. Full-Time Employee");
        System.out.println("2. Hourly Employee");
        int employeeTypeChoice = readIntInRange("Enter your selection: ", 1, 2);

        String employeeId = readRequiredText("Employee ID: ");
        if (findEmployeeById(employeeId) != null) {
            throw new InvalidInputException("Duplicate employee ID rejected: " + employeeId);
        }

        String fullName = readRequiredText("Full Name: ");
        String department = readRequiredText("Department: ");
        String designation = readRequiredText("Designation: ");
        String employmentStatus = employeeTypeChoice == 1 ? "FULL_TIME" : "HOURLY";
        String email = readRequiredText("Email: ");
        String phoneNumber = readRequiredText("Phone Number: ");
        int totalWorkingDays = readIntNonNegative("Total working days: ");
        int daysPresent = readIntNonNegative("Days present: ");
        int daysAbsent = readIntNonNegative("Days absent: ");

        if (daysPresent + daysAbsent > totalWorkingDays) {
            throw new InvalidInputException("Present + absent days cannot exceed total working days.");
        }

        Employee employee;
        if (employeeTypeChoice == 1) {
            BigDecimal salary = readBigDecimalNonNegative("Monthly basic salary: ");
            employee = new FullTimeEmployee(
                    employeeId,
                    fullName,
                    department,
                    designation,
                    employmentStatus,
                    email,
                    phoneNumber,
                    salary,
                    totalWorkingDays,
                    daysPresent,
                    daysAbsent
            );
        } else {
            BigDecimal hourlyRate = readBigDecimalNonNegative("Hourly rate: ");
            BigDecimal hoursWorked = readBigDecimalNonNegative("Hours worked: ");
            employee = new HourlyEmployee(
                    employeeId,
                    fullName,
                    department,
                    designation,
                    employmentStatus,
                    email,
                    phoneNumber,
                    hourlyRate,
                    hoursWorked,
                    totalWorkingDays,
                    daysPresent,
                    daysAbsent
            );
        }

        EMPLOYEES.add(employee);
        System.out.println("Employee added successfully.");
    }

    private static void viewAllEmployees() {
        if (EMPLOYEES.isEmpty()) {
            System.out.println("No employees available.");
            return;
        }

        System.out.println("\n=== EMPLOYEE LIST ===");
        for (Employee employee : EMPLOYEES) {
            System.out.println(employee.getEmployeeId()
                    + " | " + employee.getFullName()
                    + " | " + employee.getDepartment()
                    + " | " + employee.getDesignation()
                    + " | " + employee.getEmploymentStatusDisplay()
                    + " | " + employee.getEmployeeType());
        }
    }

    private static void calculatePayroll() throws EmployeeNotFoundException {
        if (EMPLOYEES.isEmpty()) {
            System.out.println("No employees available for payroll calculation.");
            return;
        }

        String employeeId = readRequiredText("Enter employee ID to calculate payroll: ");
        Employee employee = findEmployeeById(employeeId);
        if (employee == null) {
            throw new EmployeeNotFoundException("Employee ID not found: " + employeeId);
        }

        PayrollSummary summary = PAYROLL_SERVICE.calculatePayroll(employee);
        System.out.println(summary.formatForConsole());
    }

    private static void searchEmployee() {
        String employeeId = readRequiredText("Enter employee ID to search: ");
        Employee foundEmployee = findEmployeeById(employeeId);
        if (foundEmployee == null) {
            System.out.println("No employee found with ID: " + employeeId);
            return;
        }

        System.out.println("Employee found: " + foundEmployee.getFullName() + " (" + foundEmployee.getDepartment() + ")");
    }

    private static void filterEmployees() {
        if (EMPLOYEES.isEmpty()) {
            System.out.println("No employees available to filter.");
            return;
        }

        System.out.println("1. Filter by Department");
        System.out.println("2. Filter by Designation");
        System.out.println("3. Filter by Employment Status");
        int choice = readIntInRange("Choose filter type: ", 1, 3);
        String keyword = readRequiredText("Enter filter value: ");

        List<Employee> filteredEmployees = new ArrayList<>();
        switch (choice) {
            case 1 -> filteredEmployees = EMPLOYEES.stream()
                    .filter(employee -> employee.getDepartment().equalsIgnoreCase(keyword))
                    .collect(Collectors.toList());
            case 2 -> filteredEmployees = EMPLOYEES.stream()
                    .filter(employee -> employee.getDesignation().equalsIgnoreCase(keyword))
                    .collect(Collectors.toList());
            case 3 -> filteredEmployees = EMPLOYEES.stream()
                    .filter(employee -> employee.getEmploymentStatus().equalsIgnoreCase(keyword))
                    .collect(Collectors.toList());
            default -> throw new IllegalArgumentException("Filter type invalid");
        }

        if (filteredEmployees.isEmpty()) {
            System.out.println("No employee matches the search criteria.");
            return;
        }

        System.out.println("\nFiltered employees:");
        for (Employee employee : filteredEmployees) {
            System.out.println(employee.getEmployeeId() + " | " + employee.getFullName() + " | "
                    + employee.getDepartment() + " | " + employee.getDesignation());
        }
    }

    private static void saveEmployees() {
        try {
            EMPLOYEE_REPOSITORY.saveEmployees(EMPLOYEES);
            System.out.println("Employees saved successfully to data/employees.csv");
        } catch (IOException e) {
            System.out.println("Unable to save employees: " + e.getMessage());
        }
    }

    private static Employee findEmployeeById(String employeeId) {
        for (Employee employee : EMPLOYEES) {
            if (employee.getEmployeeId().equalsIgnoreCase(employeeId)) {
                return employee;
            }
        }
        return null;
    }

    private static String readRequiredText(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = SCANNER.nextLine();
            if (value != null && !value.trim().isEmpty()) {
                return value.trim();
            }
            System.out.println("This field cannot be empty. Please try again.");
        }
    }

    private static int readIntInRange(String prompt, int min, int max) {
        while (true) {
            try {
                System.out.print(prompt);
                String value = SCANNER.nextLine();
                int parsedValue = Integer.parseInt(value.trim());
                if (parsedValue < min || parsedValue > max) {
                    throw new IllegalArgumentException("Value must be between " + min + " and " + max + ".");
                }
                return parsedValue;
            } catch (NumberFormatException e) {
                System.out.println("Invalid numeric input. Please enter a valid whole number.");
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    private static int readIntNonNegative(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                String value = SCANNER.nextLine();
                int parsedValue = Integer.parseInt(value.trim());
                if (parsedValue < 0) {
                    throw new IllegalArgumentException("Value cannot be negative.");
                }
                return parsedValue;
            } catch (NumberFormatException e) {
                System.out.println("Invalid numeric input. Please enter a valid whole number.");
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    private static BigDecimal readBigDecimalNonNegative(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                String value = SCANNER.nextLine();
                BigDecimal parsedValue = new BigDecimal(value.trim());
                if (parsedValue.compareTo(BigDecimal.ZERO) < 0) {
                    throw new IllegalArgumentException("Value cannot be negative.");
                }
                return parsedValue.setScale(2, java.math.RoundingMode.HALF_UP);
            } catch (NumberFormatException e) {
                System.out.println("Invalid numeric input. Please enter a valid decimal value.");
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }
    }
}
