import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule, DecimalPipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { AnalyticsService } from '../../services/analytics';
import {
  SalarySummaryResponse,
  SalaryGroupResponse,
  CurrencySalaryStats
} from '../../models/analytics.model';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule, DecimalPipe, FormsModule],
  templateUrl: './dashboard.html',
  styleUrl: './dashboard.scss'
})
export class DashboardComponent implements OnInit {

  summary: SalarySummaryResponse | null = null;
  departmentStatistics: SalaryGroupResponse[] = [];
  countryStatistics: SalaryGroupResponse[] = [];

  loading = true;
  error = '';
  selectedCurrency = 'ALL';

  constructor(
    private analyticsService: AnalyticsService,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.loadDashboard();
  }

  loadDashboard(): void {
    this.loading = true;
    this.error = '';

    let completedRequests = 0;
    let failed = false;

    const completeRequest = (): void => {
      completedRequests++;

      if (completedRequests === 3) {
        this.loading = false;
        this.cdr.detectChanges();
      }
    };

    this.analyticsService.getSalarySummary().subscribe({
      next: (response) => {
        this.summary = response;
        completeRequest();
      },
      error: (err) => {
        console.error('Salary Summary API Error:', err);
        failed = true;
        this.error = 'Unable to load salary summary.';
        completeRequest();
      }
    });

    this.analyticsService.getSalaryByDepartment().subscribe({
      next: (response) => {
        this.departmentStatistics = response;
        completeRequest();
      },
      error: (err) => {
        console.error('Department Analytics API Error:', err);
        failed = true;
        this.error = 'Unable to load department analytics.';
        completeRequest();
      }
    });

    this.analyticsService.getSalaryByCountry().subscribe({
      next: (response) => {
        this.countryStatistics = response;
        completeRequest();
      },
      error: (err) => {
        console.error('Country Analytics API Error:', err);
        failed = true;
        this.error = 'Unable to load country analytics.';
        completeRequest();
      }
    });
  }

  get currencies(): CurrencySalaryStats[] {
    return this.summary?.currencyStatistics ?? [];
  }

  getCurrencyTotal(count: number): number {
    return this.currencies.reduce(
      (total, item) => total + item.totalPayroll,
      0
    );
  }

  getDepartmentPercentage(count: number): number {
    const maximum = Math.max(
      ...this.departmentStatistics.map(item => item.employeeCount),
      1
    );

    return (count / maximum) * 100;
  }

  getCountryPercentage(count: number): number {
    const maximum = Math.max(
      ...this.countryStatistics.map(item => item.employeeCount),
      1
    );

    return (count / maximum) * 100;
  }

  trackByCurrency(index: number, item: CurrencySalaryStats): string {
    return item.currency;
  }

  trackByGroup(index: number, item: SalaryGroupResponse): string {
    return `${item.groupName}-${item.currency}`;
  }

  get availableCurrencies(): string[] {
    return [
      ...new Set(this.departmentStatistics.map(item => item.currency))
    ].sort();
  }

  get filteredDepartmentStatistics(): SalaryGroupResponse[] {
    if (this.selectedCurrency === 'ALL') {
      return this.departmentStatistics;
    }

    return this.departmentStatistics.filter(
      item => item.currency === this.selectedCurrency
    );
  }

  get departmentChartData(): { groupName: string; employeeCount: number }[] {
  const groups = new Map<string, number>();

  this.filteredDepartmentStatistics.forEach(item => {
    groups.set(
      item.groupName,
      (groups.get(item.groupName) ?? 0) + item.employeeCount
    );
  });

    return Array.from(groups, ([groupName, employeeCount]) => ({
      groupName,
      employeeCount
    }));
  }

  get countryChartData(): { groupName: string; employeeCount: number }[] {
    const groups = new Map<string, number>();

    this.countryStatistics.forEach(item => {
      groups.set(
        item.groupName,
        (groups.get(item.groupName) ?? 0) + item.employeeCount
      );
    });

    return Array.from(groups, ([groupName, employeeCount]) => ({
      groupName,
      employeeCount
    }));
  }

  get maximumSalaryPayroll(): number {
    return Math.max(
      ...this.currencies.map(item => item.totalPayroll),
      1
    );
  }

  get maximumDepartmentEmployees(): number {
    return Math.max(
      ...this.departmentChartData.map(item => item.employeeCount),
      1
    );
  }

  get maximumCountryEmployees(): number {
    return Math.max(
      ...this.countryChartData.map(item => item.employeeCount),
      1
    );
  }

  getSalaryBarHeight(value: number): number {
    return (value / this.maximumSalaryPayroll) * 150;
  }

  getDepartmentBarHeight(value: number): number {
    return (value / this.maximumDepartmentEmployees) * 145;
  }

  getCountryBarHeight(value: number): number {
    return (value / this.maximumCountryEmployees) * 145;
  }
}
