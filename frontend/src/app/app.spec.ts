import { TestBed } from '@angular/core/testing';
import { of } from 'rxjs';
import { beforeEach, describe, expect, it, vi } from 'vitest';

import { App } from './app';
import { EmployeeService } from './services/employee';

describe('App', () => {
  const employeeService = {
    getEmployees: vi.fn().mockReturnValue(of({
      content: [], page: 0, size: 20, totalElements: 0, totalPages: 0
    }))
  };

  beforeEach(async () => {
    employeeService.getEmployees.mockClear();
    await TestBed.configureTestingModule({
      imports: [App],
      providers: [{ provide: EmployeeService, useValue: employeeService }]
    }).compileComponents();
  });

  it('renders the employee management page', () => {
    const fixture = TestBed.createComponent(App);
    fixture.detectChanges();

    expect(fixture.nativeElement.querySelector('app-employees')).not.toBeNull();
  });
});
