package com.incubyte.salary_management.analytics;

import java.math.BigDecimal;

public record SalaryGroupResponse(
        String groupName,
        String currency,
        long employeeCount,
        BigDecimal totalPayroll,
        BigDecimal averageSalary
) {
}