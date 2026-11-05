package com.incubyte.salary_management.employee;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface EmployeeRepository extends JpaRepository<Employee, Long>, JpaSpecificationExecutor<Employee> {

    Optional<Employee> findByEmployeeId(String employeeId);

    boolean existsByEmployeeId(String employeeId);

    @Query("select e.employeeId from Employee e")
    List<String> findAllEmployeeIds();

    // Salary summary grouped by currency
    @Query("""
            SELECT e.currency, COUNT(e), SUM(e.salary),
                   AVG(e.salary), MIN(e.salary), MAX(e.salary)
            FROM Employee e
            GROUP BY e.currency
            ORDER BY e.currency
            """)
    List<Object[]> getSalarySummaryByCurrency();

    // Salary statistics grouped by department and currency
    @Query("""
            SELECT e.department, e.currency, COUNT(e),
                   SUM(e.salary), AVG(e.salary)
            FROM Employee e
            GROUP BY e.department, e.currency
            ORDER BY e.department, e.currency
            """)
    List<Object[]> getSalaryStatisticsByDepartment();

    // Salary statistics grouped by country and currency
    @Query("""
            SELECT e.country, e.currency, COUNT(e),
                   SUM(e.salary), AVG(e.salary)
            FROM Employee e
            GROUP BY e.country, e.currency
            ORDER BY e.country, e.currency
            """)
    List<Object[]> getSalaryStatisticsByCountry();
}
