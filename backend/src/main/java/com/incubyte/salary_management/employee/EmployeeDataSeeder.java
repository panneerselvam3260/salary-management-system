package com.incubyte.salary_management.employee;

import org.springframework.boot.CommandLineRunner;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Component
public class EmployeeDataSeeder implements CommandLineRunner {

    private static final int TARGET_EMPLOYEE_COUNT = 10_000;
    private static final int BATCH_SIZE = 500;

    private static final String[] DEPARTMENTS = {
            "Engineering",
            "Finance",
            "Human Resources",
            "Sales",
            "Marketing",
            "Operations",
            "Information Technology",
            "Legal",
            "Customer Support",
            "Product"
    };

    private static final String[] JOB_TITLES = {
            "Software Engineer",
            "Senior Software Engineer",
            "Business Analyst",
            "Financial Analyst",
            "HR Specialist",
            "Sales Executive",
            "Marketing Specialist",
            "Operations Manager",
            "Product Manager",
            "Support Engineer"
    };

    private static final String[] COUNTRIES = {
            "India",
            "United States",
            "United Kingdom",
            "Germany",
            "Canada",
            "Australia",
            "Singapore",
            "United Arab Emirates"
    };

    private static final String[] CURRENCIES = {
            "INR",
            "USD",
            "GBP",
            "EUR",
            "CAD",
            "AUD",
            "SGD",
            "AED"
    };

    private final EmployeeRepository employeeRepository;

    @Value("${app.seed.enabled:false}")
    private boolean seedEnabled;

    public EmployeeDataSeeder(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (!seedEnabled) {
            return;
        }

        seedEmployees();
    }

    public int seedEmployees() {
        long currentCount = employeeRepository.count();

        if (currentCount >= TARGET_EMPLOYEE_COUNT) {
            return 0;
        }

        Set<String> existingEmployeeIds =
                new HashSet<>(employeeRepository.findAllEmployeeIds());

        List<Employee> employeesToCreate = new ArrayList<>();

        for (int i = 1; i <= TARGET_EMPLOYEE_COUNT; i++) {
            String employeeId = String.format("EMP%05d", i);

            if (existingEmployeeIds.contains(employeeId)) {
                continue;
            }

            employeesToCreate.add(createEmployee(i, employeeId));
        }

        int createdCount = 0;

        for (int start = 0; start < employeesToCreate.size(); start += BATCH_SIZE) {
            int end = Math.min(start + BATCH_SIZE, employeesToCreate.size());

            employeeRepository.saveAll(
                    employeesToCreate.subList(start, end)
            );

            createdCount += end - start;
        }

        return createdCount;
    }

    private Employee createEmployee(int index, String employeeId) {
        int departmentIndex = (index - 1) % DEPARTMENTS.length;
        int countryIndex = (index - 1) % COUNTRIES.length;

        BigDecimal salary = calculateSalary(index, countryIndex);

        return new Employee(
                employeeId,
                "Employee " + String.format("%05d", index),
                DEPARTMENTS[departmentIndex],
                JOB_TITLES[departmentIndex],
                COUNTRIES[countryIndex],
                salary,
                CURRENCIES[countryIndex]
        );
    }

    private BigDecimal calculateSalary(int index, int countryIndex) {
        double[] baseSalaries = {
                60000,
                70000,
                50000,
                55000,
                65000,
                60000,
                50000,
                55000
        };

        double baseSalary = baseSalaries[countryIndex];

        double increment = (index % 10) * 2500;

        return BigDecimal.valueOf(baseSalary + increment)
                .setScale(2);
    }
}