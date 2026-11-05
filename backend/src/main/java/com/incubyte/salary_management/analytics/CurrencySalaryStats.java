package com.incubyte.salary_management.analytics;

import java.math.BigDecimal;

public record CurrencySalaryStats(
        String currency,
        long employeeCount,
        BigDecimal totalPayroll,
        BigDecimal averageSalary,
        BigDecimal minimumSalary,
        BigDecimal maximumSalary
) {
}