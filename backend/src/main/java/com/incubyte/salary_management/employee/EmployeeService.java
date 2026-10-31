package com.incubyte.salary_management.employee;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class EmployeeService {

    private static final int DEFAULT_PAGE_SIZE = 20;
    private static final int MAX_PAGE_SIZE = 100;

    private static final List<String> ALLOWED_SORT_FIELDS = List.of(
            "employeeId",
            "name",
            "department",
            "jobTitle",
            "country",
            "salary",
            "currency"
    );

    private final EmployeeRepository employeeRepository;

    public EmployeeService(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    public EmployeeResponse create(EmployeeRequest request) {

        if (employeeRepository.existsByEmployeeId(request.employeeId())) {
            throw new IllegalArgumentException(
                    "Employee ID already exists: " + request.employeeId()
            );
        }

        Employee employee = new Employee(
                request.employeeId(),
                request.name(),
                request.department(),
                request.jobTitle(),
                request.country(),
                request.salary(),
                request.currency()
        );

        Employee savedEmployee = employeeRepository.save(employee);

        return EmployeeResponse.from(savedEmployee);
    }

    @Transactional(readOnly = true)
    public List<EmployeeResponse> getAll() {
        return employeeRepository.findAll()
                .stream()
                .map(EmployeeResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public EmployeePageResponse getAll(
            int page,
            int size,
            String search,
            String department,
            String country,
            String sortBy,
            String sortDirection
    ) {

        int validatedPage = Math.max(page, 0);

        int validatedSize;

        if (size <= 0) {
            validatedSize = DEFAULT_PAGE_SIZE;
        } else {
            validatedSize = Math.min(size, MAX_PAGE_SIZE);
        }

        String validatedSortBy =
                ALLOWED_SORT_FIELDS.contains(sortBy)
                        ? sortBy
                        : "name";

        Sort.Direction direction =
                "desc".equalsIgnoreCase(sortDirection)
                        ? Sort.Direction.DESC
                        : Sort.Direction.ASC;

        Pageable pageable = PageRequest.of(
                validatedPage,
                validatedSize,
                Sort.by(direction, validatedSortBy)
        );

        Page<Employee> employeePage = employeeRepository.findAll(
                EmployeeSpecification.filter(
                        search,
                        department,
                        country
                ),
                pageable
        );

        List<EmployeeResponse> employees =
                employeePage.getContent()
                        .stream()
                        .map(EmployeeResponse::from)
                        .toList();

        return new EmployeePageResponse(
                employees,
                employeePage.getNumber(),
                employeePage.getSize(),
                employeePage.getTotalElements(),
                employeePage.getTotalPages()
        );
    }

    @Transactional(readOnly = true)
    public EmployeeResponse getById(Long id) {

        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Employee not found with ID: " + id
                        )
                );

        return EmployeeResponse.from(employee);
    }

    public EmployeeResponse update(Long id, EmployeeRequest request) {

        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Employee not found with ID: " + id
                        )
                );

        employee.update(
                request.name(),
                request.department(),
                request.jobTitle(),
                request.country(),
                request.salary(),
                request.currency()
        );

        Employee updatedEmployee = employeeRepository.save(employee);

        return EmployeeResponse.from(updatedEmployee);
    }

    public void delete(Long id) {

        if (!employeeRepository.existsById(id)) {
            throw new IllegalArgumentException(
                    "Employee not found with ID: " + id
            );
        }

        employeeRepository.deleteById(id);
    }
}