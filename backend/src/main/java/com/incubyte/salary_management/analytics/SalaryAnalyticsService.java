
package com.incubyte.salary_management.analytics;

import com.incubyte.salary_management.employee.EmployeeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class SalaryAnalyticsService {

    private final EmployeeRepository employeeRepository;

    public SalaryAnalyticsService(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    private BigDecimal toBigDecimal(Object value) {
        if (value == null) {
            return BigDecimal.ZERO;
        }

        if (value instanceof BigDecimal decimal) {
            return decimal;
        }

        if (value instanceof Number number) {
            return BigDecimal.valueOf(number.doubleValue());
        }

        throw new IllegalArgumentException(
                "Unsupported numeric result type: " + value.getClass().getName()
        );
    }

    public SalarySummaryResponse getSalarySummary() {

        List<CurrencySalaryStats> statistics =
                employeeRepository.getSalarySummaryByCurrency()
                        .stream()
                        .map(row -> new CurrencySalaryStats(
                                (String) row[0],
                                ((Number) row[1]).longValue(),
                                toBigDecimal(row[2]),
                                toBigDecimal(row[3]),
                                toBigDecimal(row[4]),
                                toBigDecimal(row[5])
                        ))
                        .toList();

        long totalEmployees = statistics.stream()
                .mapToLong(CurrencySalaryStats::employeeCount)
                .sum();

        return new SalarySummaryResponse(totalEmployees, statistics);
    }

    public List<SalaryGroupResponse> getSalaryByDepartment() {

        return employeeRepository.getSalaryStatisticsByDepartment()
                .stream()
                .map(row -> new SalaryGroupResponse(
                        (String) row[0],
                        (String) row[1],
                        ((Number) row[2]).longValue(),
                        toBigDecimal(row[3]),
                        toBigDecimal(row[4])
                ))
                .toList();
    }

    public List<SalaryGroupResponse> getSalaryByCountry() {

        return employeeRepository.getSalaryStatisticsByCountry()
                .stream()
                .map(row -> new SalaryGroupResponse(
                        (String) row[0],
                        (String) row[1],
                        ((Number) row[2]).longValue(),
                        toBigDecimal(row[3]),
                        toBigDecimal(row[4])
                ))
                .toList();
    }
}
