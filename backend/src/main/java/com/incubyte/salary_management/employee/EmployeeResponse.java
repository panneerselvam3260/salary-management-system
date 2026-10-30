package com.incubyte.salary_management.employee;

import java.math.BigDecimal;

public record EmployeeResponse(
        Long id,
        String employeeId,
        String name,
        String department,
        String jobTitle,
        String country,
        BigDecimal salary,
        String currency
) {

    public static EmployeeResponse from(Employee employee) {
        return new EmployeeResponse(
                employee.getId(),
                employee.getEmployeeId(),
                employee.getName(),
                employee.getDepartment(),
                employee.getJobTitle(),
                employee.getCountry(),
                employee.getSalary(),
                employee.getCurrency()
        );
    }
}