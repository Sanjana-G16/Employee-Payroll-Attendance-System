package model;

import exception.InvalidInputException;
import java.math.BigDecimal;
import java.util.Objects;

public abstract class Employee {
    private String employeeId;
    private String fullName;
    private String department;
    private String designation;
    private String employmentStatus;
    private String email;
    private String phoneNumber;
    private int totalWorkingDays;
    private int daysPresent;
    private int daysAbsent;

    protected Employee(
            String employeeId,
            String fullName,
            String department,
            String designation,
            String employmentStatus,
            String email,
            String phoneNumber,
            int totalWorkingDays,
            int daysPresent,
            int daysAbsent) throws InvalidInputException {
        setEmployeeId(employeeId);
        setFullName(fullName);
        setDepartment(department);
        setDesignation(designation);
        setEmploymentStatus(employmentStatus);
        setEmail(email);
        setPhoneNumber(phoneNumber);
        setTotalWorkingDays(totalWorkingDays);
        setDaysPresent(daysPresent);
        setDaysAbsent(daysAbsent);
        validateAttendance();
    }

    public static void validateRequiredText(String fieldName, String value) throws InvalidInputException {
        if (value == null || value.trim().isEmpty()) {
            throw new InvalidInputException(fieldName + " cannot be empty.");
        }
    }

    public static void validateMoney(String fieldName, BigDecimal value) throws InvalidInputException {
        if (value == null || value.compareTo(BigDecimal.ZERO) < 0) {
            throw new InvalidInputException(fieldName + " cannot be negative or null.");
        }
    }

    public static void validateNonNegativeInteger(String fieldName, int value) throws InvalidInputException {
        if (value < 0) {
            throw new InvalidInputException(fieldName + " cannot be negative.");
        }
    }

    public void validateAttendance() throws InvalidInputException {
        if (totalWorkingDays < 0) {
            throw new InvalidInputException("Total working days cannot be negative.");
        }
        if (daysPresent < 0) {
            throw new InvalidInputException("Days present cannot be negative.");
        }
        if (daysAbsent < 0) {
            throw new InvalidInputException("Days absent cannot be negative.");
        }
        if (daysPresent + daysAbsent > totalWorkingDays) {
            throw new InvalidInputException("Present + absent days cannot exceed total working days.");
        }
    }

    public abstract BigDecimal calculateGrossSalary();

    public abstract String getEmployeeType();

    public String getEmploymentStatusDisplay() {
        if (employmentStatus == null || employmentStatus.trim().isEmpty()) {
            return "Unknown";
        }

        String normalized = employmentStatus.replace("_", " ").trim();
        String[] words = normalized.split(" ");
        StringBuilder formatted = new StringBuilder();

        for (String word : words) {
            if (word.isEmpty()) {
                continue;
            }
            if (formatted.length() > 0) {
                formatted.append(" ");
            }
            formatted.append(Character.toUpperCase(word.charAt(0)))
                    .append(word.substring(1).toLowerCase());
        }

        return formatted.toString();
    }

    public String getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(String employeeId) throws InvalidInputException {
        validateRequiredText("Employee ID", employeeId);
        this.employeeId = employeeId.trim();
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) throws InvalidInputException {
        validateRequiredText("Employee name", fullName);
        this.fullName = fullName.trim();
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) throws InvalidInputException {
        validateRequiredText("Department", department);
        this.department = department.trim();
    }

    public String getDesignation() {
        return designation;
    }

    public void setDesignation(String designation) throws InvalidInputException {
        validateRequiredText("Designation", designation);
        this.designation = designation.trim();
    }

    public String getEmploymentStatus() {
        return employmentStatus;
    }

    public void setEmploymentStatus(String employmentStatus) throws InvalidInputException {
        validateRequiredText("Employment status", employmentStatus);
        this.employmentStatus = employmentStatus.trim();
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) throws InvalidInputException {
        validateRequiredText("Email", email);
        if (!email.contains("@")) {
            throw new InvalidInputException("Email must contain '@'.");
        }
        this.email = email.trim();
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) throws InvalidInputException {
        validateRequiredText("Phone number", phoneNumber);
        if (!phoneNumber.matches("\\d{10,15}")) {
            throw new InvalidInputException("Phone number must contain 10 to 15 digits.");
        }
        this.phoneNumber = phoneNumber.trim();
    }

    public int getTotalWorkingDays() {
        return totalWorkingDays;
    }

    public void setTotalWorkingDays(int totalWorkingDays) throws InvalidInputException {
        validateNonNegativeInteger("Total working days", totalWorkingDays);
        this.totalWorkingDays = totalWorkingDays;
    }

    public int getDaysPresent() {
        return daysPresent;
    }

    public void setDaysPresent(int daysPresent) throws InvalidInputException {
        validateNonNegativeInteger("Days present", daysPresent);
        this.daysPresent = daysPresent;
    }

    public int getDaysAbsent() {
        return daysAbsent;
    }

    public void setDaysAbsent(int daysAbsent) throws InvalidInputException {
        validateNonNegativeInteger("Days absent", daysAbsent);
        this.daysAbsent = daysAbsent;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Employee employee = (Employee) o;
        return Objects.equals(employeeId, employee.employeeId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(employeeId);
    }

    @Override
    public String toString() {
        return "Employee{" +
                "employeeId='" + employeeId + '\'' +
                ", fullName='" + fullName + '\'' +
                ", department='" + department + '\'' +
                ", designation='" + designation + '\'' +
                ", employmentStatus='" + employmentStatus + '\'' +
                '}';
    }
}
