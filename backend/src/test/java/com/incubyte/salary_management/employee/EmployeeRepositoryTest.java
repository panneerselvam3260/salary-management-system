package com.incubyte.salary_management.employee;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class EmployeeRepositoryTest {

    @Autowired
    private EmployeeRepository employeeRepository;

    @Test
    void shouldFindEmployeeByEmployeeId() {
        Employee employee = new Employee(
                "EMP00001",
                "John Smith",
                "Engineering",
                "Software Engineer",
                "India",
                new BigDecimal("950000.00"),
                "INR"
        );

        employeeRepository.save(employee);

        Optional<Employee> result =
                employeeRepository.findByEmployeeId("EMP00001");

        assertThat(result).isPresent();
        assertThat(result.get().getName()).isEqualTo("John Smith");
    }

    @Test
    void shouldCheckEmployeeIdExists() {
        Employee employee = new Employee(
                "EMP00002",
                "Jane Smith",
                "Finance",
                "Financial Analyst",
                "India",
                new BigDecimal("750000.00"),
                "INR"
        );

        employeeRepository.save(employee);

        assertThat(employeeRepository.existsByEmployeeId("EMP00002")).isTrue();
        assertThat(employeeRepository.existsByEmployeeId("EMP99999")).isFalse();
    }
}