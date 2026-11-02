import { ComponentFixture, TestBed } from '@angular/core/testing';
import { of } from 'rxjs';
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';

import { Employee } from '../../models/employee.model';
import { EmployeePageResponse, EmployeeService } from '../../services/employee';
import { EmployeesComponent } from './employees';

const employee: Employee = {
  id: 1, employeeId: 'EMP00001', name: 'Employee 00001',
  department: 'Engineering', jobTitle: 'Software Engineer',
  country: 'India', salary: 62500, currency: 'INR'
};
const page: EmployeePageResponse = {
  content: [employee], page: 0, size: 20,
  totalElements: 10000, totalPages: 500
};

describe('EmployeesComponent', () => {
  let component: EmployeesComponent;
  let fixture: ComponentFixture<EmployeesComponent>;
  let employeeService: any;

  beforeEach(async () => {
    employeeService = {
      getEmployees: vi.fn().mockReturnValue(of(page)),
      getEmployee: vi.fn().mockReturnValue(of(employee)),
      createEmployee: vi.fn().mockReturnValue(of(employee)),
      updateEmployee: vi.fn().mockReturnValue(of(employee)),
      deleteEmployee: vi.fn().mockReturnValue(of(void 0))
    };
    await TestBed.configureTestingModule({
      imports: [EmployeesComponent],
      providers: [{ provide: EmployeeService, useValue: employeeService }]
    }).compileComponents();

    fixture = TestBed.createComponent(EmployeesComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
    await fixture.whenStable();
  });

  afterEach(() => vi.restoreAllMocks());

  it('loads employees and displays the total count', () => {
    expect(employeeService.getEmployees).toHaveBeenCalledWith(
      0, 20, '', '', '', 'name', 'asc'
    );
    expect(fixture.nativeElement.textContent).toContain('EMP00001');
    expect(fixture.nativeElement.textContent).toContain('Total Employees: 10000');
  });

  it('resets to page zero and sends the selected search, filters, and sort', () => {
    component.currentPage = 5;
    component.search = 'Arun';
    component.department = 'Engineering';
    component.country = 'India';
    component.sortBy = 'salary';
    component.sortDirection = 'desc';
    employeeService.getEmployees.mockClear();

    component.applyFilters();

    expect(component.currentPage).toBe(0);
    expect(employeeService.getEmployees).toHaveBeenCalledWith(
      0, 20, 'Arun', 'Engineering', 'India', 'salary', 'desc'
    );
  });

  it('marks an invalid form and prevents submission', () => {
    component.openAddEmployeeModal();
    component.saveEmployee();

    expect(component.employeeForm.touched).toBe(true);
    expect(employeeService.createEmployee).not.toHaveBeenCalled();
  });

  it('creates and updates employees through the matching service methods', () => {
    component.openAddEmployeeModal();
    component.employeeForm.setValue({
      employeeId: employee.employeeId,
      name: employee.name,
      department: employee.department,
      jobTitle: employee.jobTitle,
      country: employee.country,
      salary: employee.salary,
      currency: employee.currency
    });
    component.saveEmployee();
    expect(employeeService.createEmployee).toHaveBeenCalledWith(
      expect.objectContaining({ employeeId: employee.employeeId, salary: 62500 })
    );

    component.editEmployee(employee);
    component.employeeForm.patchValue({ salary: 80000 });
    component.saveEmployee();
    expect(employeeService.updateEmployee).toHaveBeenCalledWith(
      employee.id,
      expect.objectContaining({ salary: 80000 })
    );
  });

  it('deletes only after confirmation', () => {
    vi.spyOn(window, 'confirm').mockReturnValue(true);

    component.deleteEmployee(employee);

    expect(employeeService.deleteEmployee).toHaveBeenCalledWith(employee.id);
  });
});
