package model;

import exception.InvalidInputException;
import java.math.BigDecimal;
import java.math.RoundingMode;

public class HourlyEmployee extends Employee {
    private BigDecimal hourlyRate;
    private BigDecimal hoursWorked;

    public HourlyEmployee(
            String employeeId,
            String fullName,
            String department,
            String designation,
            String employmentStatus,
            String email,
            String phoneNumber,
            BigDecimal hourlyRate,
            BigDecimal hoursWorked,
            int totalWorkingDays,
            int daysPresent,
            int daysAbsent) throws InvalidInputException {
        super(employeeId, fullName, department, designation, employmentStatus, email, phoneNumber,
                totalWorkingDays, daysPresent, daysAbsent);
        validateRate(hourlyRate);
        validateHours(hoursWorked);
        this.hourlyRate = hourlyRate.setScale(2, RoundingMode.HALF_UP);
        this.hoursWorked = hoursWorked.setScale(2, RoundingMode.HALF_UP);
    }

    public static void validateRate(BigDecimal hourlyRate) throws InvalidInputException {
        validateMoney("Hourly rate", hourlyRate);
    }

    public static void validateHours(BigDecimal hoursWorked) throws InvalidInputException {
        validateMoney("Hours worked", hoursWorked);
    }

    public BigDecimal getHourlyRate() {
        return hourlyRate;
    }

    public void setHourlyRate(BigDecimal hourlyRate) throws InvalidInputException {
        validateRate(hourlyRate);
        this.hourlyRate = hourlyRate.setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal getHoursWorked() {
        return hoursWorked;
    }

    public void setHoursWorked(BigDecimal hoursWorked) throws InvalidInputException {
        validateHours(hoursWorked);
        this.hoursWorked = hoursWorked.setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public BigDecimal calculateGrossSalary() {
        return hourlyRate.multiply(hoursWorked).setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public String getEmployeeType() {
        return "HOURLY";
    }
}
