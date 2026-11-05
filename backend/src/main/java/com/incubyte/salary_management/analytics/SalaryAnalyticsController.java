package com.incubyte.salary_management.analytics;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/salary-analytics")
public class SalaryAnalyticsController {

    private final SalaryAnalyticsService salaryAnalyticsService;

    public SalaryAnalyticsController(
            SalaryAnalyticsService salaryAnalyticsService) {
        this.salaryAnalyticsService = salaryAnalyticsService;
    }

    @GetMapping("/summary")
    public SalarySummaryResponse getSalarySummary() {
        return salaryAnalyticsService.getSalarySummary();
    }

    @GetMapping("/by-department")
    public List<SalaryGroupResponse> getSalaryByDepartment() {
        return salaryAnalyticsService.getSalaryByDepartment();
    }

    @GetMapping("/by-country")
    public List<SalaryGroupResponse> getSalaryByCountry() {
        return salaryAnalyticsService.getSalaryByCountry();
    }
}
