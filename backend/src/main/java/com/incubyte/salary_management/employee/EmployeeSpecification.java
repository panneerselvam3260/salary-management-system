package com.incubyte.salary_management.employee;

import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public final class EmployeeSpecification {

    private EmployeeSpecification() {
    }

    public static Specification<Employee> filter(
            String search,
            String department,
            String country
    ) {
        return (root, query, criteriaBuilder) -> {

            List<Predicate> predicates = new ArrayList<>();

            if (search != null && !search.isBlank()) {
                String searchValue = "%" + search.trim().toLowerCase() + "%";

                predicates.add(
                        criteriaBuilder.or(
                                criteriaBuilder.like(
                                        criteriaBuilder.lower(root.get("employeeId")),
                                        searchValue
                                ),
                                criteriaBuilder.like(
                                        criteriaBuilder.lower(root.get("name")),
                                        searchValue
                                ),
                                criteriaBuilder.like(
                                        criteriaBuilder.lower(root.get("department")),
                                        searchValue
                                ),
                                criteriaBuilder.like(
                                        criteriaBuilder.lower(root.get("jobTitle")),
                                        searchValue
                                ),
                                criteriaBuilder.like(
                                        criteriaBuilder.lower(root.get("country")),
                                        searchValue
                                )
                        )
                );
            }

            if (department != null && !department.isBlank()) {
                predicates.add(
                        criteriaBuilder.equal(
                                criteriaBuilder.lower(root.get("department")),
                                department.trim().toLowerCase()
                        )
                );
            }

            if (country != null && !country.isBlank()) {
                predicates.add(
                        criteriaBuilder.equal(
                                criteriaBuilder.lower(root.get("country")),
                                country.trim().toLowerCase()
                        )
                );
            }

            return criteriaBuilder.and(
                    predicates.toArray(new Predicate[0])
            );
        };
    }
}