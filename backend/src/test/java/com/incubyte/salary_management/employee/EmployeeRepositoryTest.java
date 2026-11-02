package com.incubyte.salary_management.employee;

import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.util.List;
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
    @Test
    void shouldFilterEmployeesAndSortPagedResults() {
        employeeRepository.saveAll(List.of(
                new Employee("FLT00001", "FilterProbe Alpha", "Product",
                        "Product Manager", "Canada", new BigDecimal("75000.00"), "CAD"),
                new Employee("FLT00002", "FilterProbe Zulu", "Product",
                        "Product Manager", "Canada", new BigDecimal("95000.00"), "CAD"),
                new Employee("FLT00003", "FilterProbe Sales", "Sales",
                        "Sales Executive", "Canada", new BigDecimal("85000.00"), "CAD"),
                new Employee("FLT00004", "FilterProbe India", "Product",
                        "Product Manager", "India", new BigDecimal("90000.00"), "INR")
        ));

        Page<Employee> result = employeeRepository.findAll(
                EmployeeSpecification.filter("filterprobe", "product", "canada"),
                PageRequest.of(0, 1, Sort.by(Sort.Direction.DESC, "salary"))
        );

        assertThat(result.getTotalElements()).isEqualTo(2);
        assertThat(result.getNumberOfElements()).isEqualTo(1);
        assertThat(result.getContent())
                .extracting(Employee::getEmployeeId)
                .containsExactly("FLT00002");
    }
}