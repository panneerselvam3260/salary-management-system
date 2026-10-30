package com.incubyte.salary_management.employee;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(
    name = "employees",
    indexes = {
        @Index(name = "idx_employee_department", columnList = "department"),
        @Index(name = "idx_employee_country", columnList = "country")
    }
)
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "employee_id", nullable = false, unique = true, length = 20)
    private String employeeId;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 100)
    private String department;

    @Column(name = "job_title", nullable = false, length = 100)
    private String jobTitle;

    @Column(nullable = false, length = 100)
    private String country;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal salary;

    @Column(nullable = false, length = 3)
    private String currency;

    protected Employee() {
    }

    public Employee(String employeeId, String name, String department,
                    String jobTitle, String country, BigDecimal salary,
                    String currency) {
        this.employeeId = employeeId;
        this.name = name;
        this.department = department;
        this.jobTitle = jobTitle;
        this.country = country;
        this.salary = salary;
        this.currency = currency;
    }

    public Long getId() {
        return id;
    }

    public String getEmployeeId() {
        return employeeId;
    }

    public String getName() {
        return name;
    }

    public String getDepartment() {
        return department;
    }

    public String getJobTitle() {
        return jobTitle;
    }

    public String getCountry() {
        return country;
    }

    public BigDecimal getSalary() {
        return salary;
    }

    public String getCurrency() {
        return currency;
    }

    public void update(String name, String department, String jobTitle,
                       String country, BigDecimal salary, String currency) {
        this.name = name;
        this.department = department;
        this.jobTitle = jobTitle;
        this.country = country;
        this.salary = salary;
        this.currency = currency;
    }
}