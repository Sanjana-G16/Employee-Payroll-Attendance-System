package service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import model.Employee;
import model.FullTimeEmployee;
import model.HourlyEmployee;

public class PayrollService {
    private static final String INDIAN_RUPEE = "\u20B9";
    public static final BigDecimal FULL_TIME_TAX_RATE = new BigDecimal("0.10");
    public static final BigDecimal HOURLY_TAX_RATE = new BigDecimal("0.08");

    public PayrollSummary calculatePayroll(Employee employee) {
        BigDecimal grossSalary = employee.calculateGrossSalary();
        BigDecimal taxDeduction = calculateTax(employee, grossSalary);
        BigDecimal attendancePenalty = calculateAttendancePenalty(employee, grossSalary);
        BigDecimal netSalary = grossSalary.subtract(taxDeduction).subtract(attendancePenalty);

        return new PayrollSummary(
                employee.getEmployeeId(),
                employee.getFullName(),
                employee.getDepartment(),
                employee.getDesignation(),
                employee.getEmploymentStatusDisplay(),
                grossSalary.setScale(2, RoundingMode.HALF_UP),
                taxDeduction.setScale(2, RoundingMode.HALF_UP),
                attendancePenalty.setScale(2, RoundingMode.HALF_UP),
                netSalary.setScale(2, RoundingMode.HALF_UP)
        );
    }

    public BigDecimal calculateTax(Employee employee, BigDecimal grossSalary) {
        BigDecimal rate = employee instanceof FullTimeEmployee ? FULL_TIME_TAX_RATE : HOURLY_TAX_RATE;
        return grossSalary.multiply(rate).setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal calculateAttendancePenalty(Employee employee, BigDecimal grossSalary) {
        int absentDays = employee.getDaysAbsent();
        if (absentDays <= 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }

        if (employee instanceof FullTimeEmployee) {
            int totalWorkingDays = employee.getTotalWorkingDays();
            BigDecimal dailySalary = totalWorkingDays > 0
                    ? grossSalary.divide(BigDecimal.valueOf(totalWorkingDays), 2, RoundingMode.HALF_UP)
                    : grossSalary;
            return dailySalary.multiply(BigDecimal.valueOf(absentDays)).setScale(2, RoundingMode.HALF_UP);
        }

        if (employee instanceof HourlyEmployee hourlyEmployee) {
            BigDecimal dailyRate = hourlyEmployee.getHourlyRate().multiply(BigDecimal.valueOf(8));
            return dailyRate.multiply(BigDecimal.valueOf(absentDays)).setScale(2, RoundingMode.HALF_UP);
        }

        return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
    }

    public static final class PayrollSummary {
        private final String employeeId;
        private final String fullName;
        private final String department;
        private final String designation;
        private final String employmentType;
        private final BigDecimal grossSalary;
        private final BigDecimal taxDeduction;
        private final BigDecimal attendancePenalty;
        private final BigDecimal netSalary;

        public PayrollSummary(
                String employeeId,
                String fullName,
                String department,
                String designation,
                String employmentType,
                BigDecimal grossSalary,
                BigDecimal taxDeduction,
                BigDecimal attendancePenalty,
                BigDecimal netSalary) {
            this.employeeId = employeeId;
            this.fullName = fullName;
            this.department = department;
            this.designation = designation;
            this.employmentType = employmentType;
            this.grossSalary = grossSalary;
            this.taxDeduction = taxDeduction;
            this.attendancePenalty = attendancePenalty;
            this.netSalary = netSalary;
        }

        public String getEmployeeId() {
            return employeeId;
        }

        public String getFullName() {
            return fullName;
        }

        public String getDepartment() {
            return department;
        }

        public String getDesignation() {
            return designation;
        }

        public String getEmploymentType() {
            return employmentType;
        }

        public BigDecimal getGrossSalary() {
            return grossSalary;
        }

        public BigDecimal getTaxDeduction() {
            return taxDeduction;
        }

        public BigDecimal getAttendancePenalty() {
            return attendancePenalty;
        }

        public BigDecimal getNetSalary() {
            return netSalary;
        }

        public String formatForConsole() {
            return "\n========================================\n"
                    + "EMPLOYEE PAYROLL SUMMARY\n"
                    + "Employee ID      : " + employeeId + "\n"
                    + "Employee Name    : " + fullName + "\n"
                    + "Department       : " + department + "\n"
                    + "Designation      : " + designation + "\n"
                    + "Employment Type  : " + employmentType + "\n\n"
                    + "Gross Salary     : " + INDIAN_RUPEE + formatMoney(grossSalary) + "\n"
                    + "Tax Deduction    : " + INDIAN_RUPEE + formatMoney(taxDeduction) + "\n"
                    + "Attendance Penalty: " + INDIAN_RUPEE + formatMoney(attendancePenalty) + "\n"
                    + "Net Salary       : " + INDIAN_RUPEE + formatMoney(netSalary) + "\n"
                    + "========================================";
        }

        private String formatMoney(BigDecimal value) {
            return String.format("%.2f", value);
        }
    }
}
