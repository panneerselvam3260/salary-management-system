
package com.incubyte.salary_management.analytics;

import com.incubyte.salary_management.employee.EmployeeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SalaryAnalyticsServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @InjectMocks
    private SalaryAnalyticsService salaryAnalyticsService;

    @Test
    void shouldReturnSalarySummaryGroupedByCurrency() {

        when(employeeRepository.getSalarySummaryByCurrency())
                .thenReturn(List.<Object[]>of(
                        new Object[]{
                                "INR",
                                2L,
                                new BigDecimal("125000"),
                                62500.0,
                                new BigDecimal("60000"),
                                new BigDecimal("65000")
                        },
                        new Object[]{
                                "USD",
                                1L,
                                new BigDecimal("80000"),
                                80000.0,
                                new BigDecimal("80000"),
                                new BigDecimal("80000")
                        }
                ));

        SalarySummaryResponse response =
                salaryAnalyticsService.getSalarySummary();

        assertEquals(3L, response.totalEmployees());
        assertEquals(2, response.currencyStatistics().size());

        CurrencySalaryStats inr = response.currencyStatistics().get(0);

        assertEquals("INR", inr.currency());
        assertEquals(2L, inr.employeeCount());
        assertEquals(new BigDecimal("125000"), inr.totalPayroll());
        assertEquals(new BigDecimal("62500.0"), inr.averageSalary());
        assertEquals(new BigDecimal("60000"), inr.minimumSalary());
        assertEquals(new BigDecimal("65000"), inr.maximumSalary());

        verify(employeeRepository).getSalarySummaryByCurrency();
    }

    @Test
    void shouldReturnEmptySalarySummaryWhenNoEmployeesExist() {

        when(employeeRepository.getSalarySummaryByCurrency())
                .thenReturn(List.of());

        SalarySummaryResponse response =
                salaryAnalyticsService.getSalarySummary();

        assertEquals(0L, response.totalEmployees());
        assertTrue(response.currencyStatistics().isEmpty());
    }

    @Test
    void shouldReturnSalaryStatisticsByDepartment() {

        when(employeeRepository.getSalaryStatisticsByDepartment())
                .thenReturn(List.<Object[]>of(
                        new Object[]{
                                "Engineering",
                                "INR",
                                2L,
                                new BigDecimal("125000"),
                                62500.0
                        }
                ));

        List<SalaryGroupResponse> response =
                salaryAnalyticsService.getSalaryByDepartment();

        assertEquals(1, response.size());

        SalaryGroupResponse result = response.get(0);

        assertEquals("Engineering", result.groupName());
        assertEquals("INR", result.currency());
        assertEquals(2L, result.employeeCount());
        assertEquals(new BigDecimal("125000"), result.totalPayroll());
        assertEquals(new BigDecimal("62500.0"), result.averageSalary());

        verify(employeeRepository).getSalaryStatisticsByDepartment();
    }

    @Test
    void shouldReturnSalaryStatisticsByCountry() {

        when(employeeRepository.getSalaryStatisticsByCountry())
                .thenReturn(List.<Object[]>of(
                        new Object[]{
                                "India",
                                "INR",
                                2L,
                                new BigDecimal("125000"),
                                62500.0
                        }
                ));

        List<SalaryGroupResponse> response =
                salaryAnalyticsService.getSalaryByCountry();

        assertEquals(1, response.size());

        SalaryGroupResponse result = response.get(0);

        assertEquals("India", result.groupName());
        assertEquals("INR", result.currency());
        assertEquals(2L, result.employeeCount());
        assertEquals(new BigDecimal("125000"), result.totalPayroll());
        assertEquals(new BigDecimal("62500.0"), result.averageSalary());

        verify(employeeRepository).getSalaryStatisticsByCountry();
    }

    @Test
    void shouldConvertNullNumericValuesToZero() {

        when(employeeRepository.getSalaryStatisticsByDepartment())
                .thenReturn(List.<Object[]>of(
                        new Object[]{
                                "Engineering",
                                "INR",
                                0L,
                                null,
                                null
                        }
                ));

        List<SalaryGroupResponse> response =
                salaryAnalyticsService.getSalaryByDepartment();

        assertEquals(BigDecimal.ZERO, response.get(0).totalPayroll());
        assertEquals(BigDecimal.ZERO, response.get(0).averageSalary());
    }

    @Test
    void shouldConvertBigDecimalValuesWithoutChangingThem() {

        BigDecimal salary = new BigDecimal("12345.67");

        when(employeeRepository.getSalaryStatisticsByCountry())
                .thenReturn(List.<Object[]>of(
                        new Object[]{
                                "India",
                                "INR",
                                1L,
                                salary,
                                salary
                        }
                ));

        SalaryGroupResponse response =
                salaryAnalyticsService.getSalaryByCountry().get(0);

        assertEquals(salary, response.totalPayroll());
        assertEquals(salary, response.averageSalary());
    }
}
