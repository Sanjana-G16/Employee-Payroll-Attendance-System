package model;

import exception.InvalidInputException;
import java.math.BigDecimal;
import java.math.RoundingMode;

public class FullTimeEmployee extends Employee {
    private BigDecimal monthlyBasicSalary;

    public FullTimeEmployee(
            String employeeId,
            String fullName,
            String department,
            String designation,
            String employmentStatus,
            String email,
            String phoneNumber,
            BigDecimal monthlyBasicSalary,
            int totalWorkingDays,
            int daysPresent,
            int daysAbsent) throws InvalidInputException {
        super(employeeId, fullName, department, designation, employmentStatus, email, phoneNumber,
                totalWorkingDays, daysPresent, daysAbsent);
        validateSalary(monthlyBasicSalary);
        this.monthlyBasicSalary = monthlyBasicSalary.setScale(2, RoundingMode.HALF_UP);
    }

    public static void validateSalary(BigDecimal monthlyBasicSalary) throws InvalidInputException {
        validateMoney("Monthly basic salary", monthlyBasicSalary);
    }

    public BigDecimal getMonthlyBasicSalary() {
        return monthlyBasicSalary;
    }

    public void setMonthlyBasicSalary(BigDecimal monthlyBasicSalary) throws InvalidInputException {
        validateSalary(monthlyBasicSalary);
        this.monthlyBasicSalary = monthlyBasicSalary.setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public BigDecimal calculateGrossSalary() {
        return monthlyBasicSalary;
    }

    @Override
    public String getEmployeeType() {
        return "FULL_TIME";
    }
}
