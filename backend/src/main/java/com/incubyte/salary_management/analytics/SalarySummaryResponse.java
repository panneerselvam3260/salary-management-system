package com.incubyte.salary_management.analytics;

import java.util.List;

public record SalarySummaryResponse(
        long totalEmployees,
        List<CurrencySalaryStats> currencyStatistics
) {
}