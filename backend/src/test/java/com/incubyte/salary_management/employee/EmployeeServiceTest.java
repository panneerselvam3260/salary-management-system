package com.incubyte.salary_management.employee;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;

    private EmployeeService employeeService;

    @BeforeEach
    void setUp() {
        employeeService = new EmployeeService(employeeRepository);
    }

    @Test
    void shouldCreateEmployee() {

        EmployeeRequest request = new EmployeeRequest(
                "EMP001",
                "Arun Kumar",
                "Engineering",
                "Software Engineer",
                "India",
                new BigDecimal("750000.00"),
                "INR"
        );

        Employee employee = new Employee(
                "EMP001",
                "Arun Kumar",
                "Engineering",
                "Software Engineer",
                "India",
                new BigDecimal("750000.00"),
                "INR"
        );

        when(employeeRepository.existsByEmployeeId("EMP001"))
                .thenReturn(false);

        when(employeeRepository.save(any(Employee.class)))
                .thenReturn(employee);

        EmployeeResponse response = employeeService.create(request);

        assertEquals("EMP001", response.employeeId());
        assertEquals("Arun Kumar", response.name());
        assertEquals("Engineering", response.department());
        assertEquals(new BigDecimal("750000.00"), response.salary());
        assertEquals("INR", response.currency());

        verify(employeeRepository).existsByEmployeeId("EMP001");
        verify(employeeRepository).save(any(Employee.class));
    }

    @Test
    void shouldRejectDuplicateEmployeeId() {

        EmployeeRequest request = new EmployeeRequest(
                "EMP001",
                "Arun Kumar",
                "Engineering",
                "Software Engineer",
                "India",
                new BigDecimal("750000.00"),
                "INR"
        );

        when(employeeRepository.existsByEmployeeId("EMP001"))
                .thenReturn(true);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> employeeService.create(request)
        );

        assertEquals(
                "Employee ID already exists: EMP001",
                exception.getMessage()
        );

        verify(employeeRepository, never()).save(any(Employee.class));
    }

    @Test
    void shouldGetEmployeeById() {

        Employee employee = new Employee(
                "EMP001",
                "Arun Kumar",
                "Engineering",
                "Software Engineer",
                "India",
                new BigDecimal("750000.00"),
                "INR"
        );

        when(employeeRepository.findById(1L))
                .thenReturn(Optional.of(employee));

        EmployeeResponse response = employeeService.getById(1L);

        assertEquals("EMP001", response.employeeId());
        assertEquals("Arun Kumar", response.name());
        assertEquals("Engineering", response.department());
        assertEquals("India", response.country());
    }

    @Test
    void shouldThrowExceptionWhenEmployeeNotFound() {

        when(employeeRepository.findById(999L))
                .thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> employeeService.getById(999L)
        );

        assertEquals(
                "Employee not found with ID: 999",
                exception.getMessage()
        );
    }

    @Test
    void shouldGetAllEmployees() {

        Employee employee1 = new Employee(
                "EMP001",
                "Arun Kumar",
                "Engineering",
                "Software Engineer",
                "India",
                new BigDecimal("750000.00"),
                "INR"
        );

        Employee employee2 = new Employee(
                "EMP002",
                "John Smith",
                "Finance",
                "Finance Manager",
                "USA",
                new BigDecimal("85000.00"),
                "USD"
        );

        when(employeeRepository.findAll())
                .thenReturn(List.of(employee1, employee2));

        List<EmployeeResponse> employees = employeeService.getAll();

        assertEquals(2, employees.size());
        assertEquals("EMP001", employees.get(0).employeeId());
        assertEquals("EMP002", employees.get(1).employeeId());
    }

    @Test
    void shouldUpdateEmployee() {

        Employee employee = new Employee(
                "EMP001",
                "Arun Kumar",
                "Engineering",
                "Software Engineer",
                "India",
                new BigDecimal("750000.00"),
                "INR"
        );

        EmployeeRequest request = new EmployeeRequest(
                "EMP001",
                "Arun Kumar",
                "Engineering",
                "Senior Software Engineer",
                "India",
                new BigDecimal("950000.00"),
                "INR"
        );

        when(employeeRepository.findById(1L))
                .thenReturn(Optional.of(employee));

        when(employeeRepository.save(employee))
                .thenReturn(employee);

        EmployeeResponse response = employeeService.update(1L, request);

        assertEquals("Senior Software Engineer", response.jobTitle());
        assertEquals(new BigDecimal("950000.00"), response.salary());

        verify(employeeRepository).save(employee);
    }

    @Test
    void shouldDeleteEmployee() {

        when(employeeRepository.existsById(1L))
                .thenReturn(true);

        employeeService.delete(1L);

        verify(employeeRepository).deleteById(1L);
    }

    @Test
    void shouldThrowExceptionWhenDeletingMissingEmployee() {

        when(employeeRepository.existsById(999L))
                .thenReturn(false);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> employeeService.delete(999L)
        );

        assertEquals(
                "Employee not found with ID: 999",
                exception.getMessage()
        );

        verify(employeeRepository, never()).deleteById(anyLong());
    }
    @Test
    void shouldUseRequestedPageFiltersAndSort() {
        Employee employee = new Employee(
                "EMP001", "Arun Kumar", "Engineering", "Software Engineer",
                "India", new BigDecimal("750000.00"), "INR"
        );
        Pageable requestedPage =
                PageRequest.of(2, 10, Sort.by(Sort.Direction.DESC, "salary"));
        Page<Employee> employeePage =
                new PageImpl<>(List.of(employee), requestedPage, 35);
        when(employeeRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(employeePage);

        EmployeePageResponse response = employeeService.getAll(
                2, 10, "Arun", "Engineering", "India", "salary", "desc"
        );

        assertEquals(2, response.page());
        assertEquals(10, response.size());
        assertEquals(35, response.totalElements());
        assertEquals(4, response.totalPages());
        assertEquals("EMP001", response.content().get(0).employeeId());

        ArgumentCaptor<Pageable> pageableCaptor =
                ArgumentCaptor.forClass(Pageable.class);
        verify(employeeRepository).findAll(
                any(Specification.class), pageableCaptor.capture()
        );
        Pageable actualPageable = pageableCaptor.getValue();
        assertEquals(2, actualPageable.getPageNumber());
        assertEquals(10, actualPageable.getPageSize());
        assertEquals(
                Sort.Direction.DESC,
                actualPageable.getSort().getOrderFor("salary").getDirection()
        );
    }

    @Test
    void shouldClampPageAndDefaultInvalidSort() {
        when(employeeRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenAnswer(invocation -> {
                    Pageable pageable = invocation.getArgument(1);
                    return new PageImpl<>(List.<Employee>of(), pageable, 0);
                });

        EmployeePageResponse response = employeeService.getAll(
                -1, 500, "", "", "", "unsupported", "sideways"
        );

        ArgumentCaptor<Pageable> pageableCaptor =
                ArgumentCaptor.forClass(Pageable.class);
        verify(employeeRepository).findAll(
                any(Specification.class), pageableCaptor.capture()
        );
        Pageable actualPageable = pageableCaptor.getValue();
        assertEquals(0, actualPageable.getPageNumber());
        assertEquals(100, actualPageable.getPageSize());
        assertEquals(
                Sort.Direction.ASC,
                actualPageable.getSort().getOrderFor("name").getDirection()
        );
        assertEquals(0, response.page());
        assertEquals(100, response.size());
    }
}