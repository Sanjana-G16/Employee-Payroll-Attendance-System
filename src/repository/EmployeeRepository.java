package repository;

import exception.InvalidInputException;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import model.Employee;
import model.FullTimeEmployee;
import model.HourlyEmployee;

public class EmployeeRepository {
    private static final Path DATA_DIRECTORY = Paths.get("data");
    private static final Path EMPLOYEES_FILE = DATA_DIRECTORY.resolve("employees.csv");
    private static final String HEADER = "employeeId,fullName,department,designation,employmentStatus,email,phoneNumber,employeeType,monthlyBasicSalary,hourlyRate,hoursWorked,totalWorkingDays,daysPresent,daysAbsent";

    public void saveEmployees(List<Employee> employees) throws IOException {
        Files.createDirectories(DATA_DIRECTORY);

        try (BufferedWriter writer = Files.newBufferedWriter(
                EMPLOYEES_FILE,
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING,
                StandardOpenOption.WRITE)) {
            writer.write(HEADER);
            writer.newLine();

            for (Employee employee : employees) {
                writer.write(formatEmployee(employee));
                writer.newLine();
            }
        }
    }

    public List<Employee> loadEmployees() throws IOException {
        List<Employee> employees = new ArrayList<>();
        if (Files.notExists(EMPLOYEES_FILE)) {
            return employees;
        }

        try (BufferedReader reader = Files.newBufferedReader(EMPLOYEES_FILE, StandardCharsets.UTF_8)) {
            String line = reader.readLine();
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                Employee employee = parseEmployee(line);
                if (employee != null) {
                    employees.add(employee);
                }
            }
        } catch (InvalidInputException e) {
            throw new IOException("Unable to parse employee record: " + e.getMessage(), e);
        }

        return employees;
    }

    private String formatEmployee(Employee employee) {
        StringBuilder builder = new StringBuilder();
        builder.append(employee.getEmployeeId()).append(',');
        builder.append(employee.getFullName()).append(',');
        builder.append(employee.getDepartment()).append(',');
        builder.append(employee.getDesignation()).append(',');
        builder.append(employee.getEmploymentStatus()).append(',');
        builder.append(employee.getEmail()).append(',');
        builder.append(employee.getPhoneNumber()).append(',');
        builder.append(employee.getEmployeeType()).append(',');

        if (employee instanceof FullTimeEmployee fullTimeEmployee) {
            builder.append(fullTimeEmployee.getMonthlyBasicSalary()).append(',');
            builder.append("0.00").append(',');
            builder.append("0.00").append(',');
        } else if (employee instanceof HourlyEmployee hourlyEmployee) {
            builder.append("0.00").append(',');
            builder.append(hourlyEmployee.getHourlyRate()).append(',');
            builder.append(hourlyEmployee.getHoursWorked()).append(',');
        }

        builder.append(employee.getTotalWorkingDays()).append(',');
        builder.append(employee.getDaysPresent()).append(',');
        builder.append(employee.getDaysAbsent());
        return builder.toString();
    }

    private Employee parseEmployee(String line) throws InvalidInputException {
        String[] fields = line.split(",", -1);
        if (fields.length < 14) {
            throw new InvalidInputException("CSV line does not contain all fields: " + line);
        }

        String employeeId = fields[0].trim();
        String fullName = fields[1].trim();
        String department = fields[2].trim();
        String designation = fields[3].trim();
        String employmentStatus = fields[4].trim();
        String email = fields[5].trim();
        String phoneNumber = fields[6].trim();
        String employeeType = fields[7].trim();

        BigDecimal monthlyBasicSalary = parseDecimal(fields[8]);
        BigDecimal hourlyRate = parseDecimal(fields[9]);
        BigDecimal hoursWorked = parseDecimal(fields[10]);
        int totalWorkingDays = parseInteger(fields[11]);
        int daysPresent = parseInteger(fields[12]);
        int daysAbsent = parseInteger(fields[13]);

        if ("FULL_TIME".equalsIgnoreCase(employeeType)) {
            return new FullTimeEmployee(
                    employeeId,
                    fullName,
                    department,
                    designation,
                    employmentStatus,
                    email,
                    phoneNumber,
                    monthlyBasicSalary,
                    totalWorkingDays,
                    daysPresent,
                    daysAbsent
            );
        }

        if ("HOURLY".equalsIgnoreCase(employeeType)) {
            return new HourlyEmployee(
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

        throw new InvalidInputException("Unknown employee type: " + employeeType);
    }

    private BigDecimal parseDecimal(String rawValue) throws InvalidInputException {
        if (rawValue == null || rawValue.trim().isEmpty()) {
            return BigDecimal.ZERO;
        }
        try {
            return new BigDecimal(rawValue.trim());
        } catch (NumberFormatException e) {
            throw new InvalidInputException("Invalid numeric value: " + rawValue);
        }
    }

    private int parseInteger(String rawValue) throws InvalidInputException {
        if (rawValue == null || rawValue.trim().isEmpty()) {
            return 0;
        }
        try {
            return Integer.parseInt(rawValue.trim());
        } catch (NumberFormatException e) {
            throw new InvalidInputException("Invalid integer value: " + rawValue);
        }
    }
}
