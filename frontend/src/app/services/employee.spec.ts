import { provideHttpClient } from '@angular/common/http';
import {
  HttpTestingController,
  provideHttpClientTesting
} from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { afterEach, beforeEach, describe, expect, it } from 'vitest';

import { Employee } from '../models/employee.model';
import { EmployeePageResponse, EmployeeService } from './employee';

const apiUrl = 'http://localhost:8080/api/v1/employees';
const employee: Employee = {
  id: 1, employeeId: 'EMP00001', name: 'Employee 00001',
  department: 'Engineering', jobTitle: 'Software Engineer',
  country: 'India', salary: 62500, currency: 'INR'
};
const page: EmployeePageResponse = {
  content: [employee], page: 1, size: 10,
  totalElements: 21, totalPages: 3
};

describe('EmployeeService', () => {
  let service: EmployeeService;
  let httpTesting: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [EmployeeService, provideHttpClient(), provideHttpClientTesting()]
    });
    service = TestBed.inject(EmployeeService);
    httpTesting = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpTesting.verify());

  it('sends page, search, filters, and sort as query parameters', () => {
    service.getEmployees(1, 10, ' Arun ', ' Engineering ', ' India ', 'salary', 'desc')
      .subscribe((result) => expect(result).toEqual(page));

    const request = httpTesting.expectOne((candidate) => candidate.url === apiUrl);
    expect(request.request.method).toBe('GET');
    expect(request.request.params.get('page')).toBe('1');
    expect(request.request.params.get('size')).toBe('10');
    expect(request.request.params.get('search')).toBe('Arun');
    expect(request.request.params.get('department')).toBe('Engineering');
    expect(request.request.params.get('country')).toBe('India');
    expect(request.request.params.get('sortBy')).toBe('salary');
    expect(request.request.params.get('sortDirection')).toBe('desc');
    request.flush(page);
  });

  it('gets an employee by id', () => {
    service.getEmployee(1).subscribe((result) => expect(result).toEqual(employee));
    const request = httpTesting.expectOne(apiUrl + '/1');
    expect(request.request.method).toBe('GET');
    request.flush(employee);
  });

  it('creates an employee with POST', () => {
    service.createEmployee(employee).subscribe((result) => expect(result).toEqual(employee));
    const request = httpTesting.expectOne(apiUrl);
    expect(request.request.method).toBe('POST');
    expect(request.request.body).toEqual(employee);
    request.flush(employee);
  });

  it('updates an employee with PUT', () => {
    service.updateEmployee(1, employee).subscribe((result) => expect(result).toEqual(employee));
    const request = httpTesting.expectOne(apiUrl + '/1');
    expect(request.request.method).toBe('PUT');
    expect(request.request.body).toEqual(employee);
    request.flush(employee);
  });

  it('deletes an employee with DELETE', () => {
    service.deleteEmployee(1).subscribe();
    const request = httpTesting.expectOne(apiUrl + '/1');
    expect(request.request.method).toBe('DELETE');
    request.flush(null);
  });
});
