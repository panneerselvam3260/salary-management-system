export interface CurrencySalaryStats {
  currency: string;
  employeeCount: number;
  totalPayroll: number;
  averageSalary: number;
  minimumSalary: number;
  maximumSalary: number;
}

export interface SalarySummaryResponse {
  totalEmployees: number;
  currencyStatistics: CurrencySalaryStats[];
}

export interface SalaryGroupResponse {
  groupName: string;
  currency: string;
  employeeCount: number;
  totalPayroll: number;
  averageSalary: number;
}
